package com.dsatracker.service;

import com.dsatracker.dto.PdfUploadRequest;
import com.dsatracker.dto.PdfUploadResponse;
import com.dsatracker.model.Question;
import com.dsatracker.model.QuestionAttempt;
import com.dsatracker.repository.QuestionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DrivePdfUploadService {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final String OAUTH_TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String DRIVE_UPLOAD_URL =
            "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,webViewLink";

    private static final Map<Integer, String> STEP_FOLDERS = Map.of(
            1, "step1-dp",
            2, "step2-trees",
            3, "step3-graphs",
            4, "step4-dp-repair",
            5, "step5-arrays-bs-sw",
            6, "step6-weekend"
    );

    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String practiceRoot;
    private final String clientId;
    private final String clientSecret;
    private final String refreshToken;
    private final Map<Integer, String> driveFolderIds;

    public DrivePdfUploadService(
            QuestionRepository questionRepository,
            ObjectMapper objectMapper,
            @Value("${dsa.practice.root:C:\\DSA-Practice}") String practiceRoot,
            @Value("${google.drive.client-id:}") String clientId,
            @Value("${google.drive.client-secret:}") String clientSecret,
            @Value("${google.drive.refresh-token:}") String refreshToken,
            @Value("${google.drive.folder.step1:}") String step1Folder,
            @Value("${google.drive.folder.step2:}") String step2Folder,
            @Value("${google.drive.folder.step3:}") String step3Folder,
            @Value("${google.drive.folder.step4:}") String step4Folder,
            @Value("${google.drive.folder.step5:}") String step5Folder,
            @Value("${google.drive.folder.step6:}") String step6Folder) {
        this.questionRepository = questionRepository;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        this.practiceRoot = normalizePracticeRoot(practiceRoot);
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.refreshToken = refreshToken;
        this.driveFolderIds = Map.of(
                1, step1Folder,
                2, step2Folder,
                3, step3Folder,
                4, step4Folder,
                5, step5Folder,
                6, step6Folder
        );
    }

    @Transactional
    public PdfUploadResponse convertAndUpload(Integer questionId, PdfUploadRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Question not found: " + questionId));

        EnumSet<QuestionAttempt.Language> langs = EnumSet.copyOf(request.languages());
        List<SourceSection> sections = new ArrayList<>();
        for (QuestionAttempt.Language lang : langs) {
            Path filePath = resolveLocalNotepadPath(question, lang, request.stage());
            if (!Files.isRegularFile(filePath)) {
                throw new IllegalArgumentException("Local Notepad file not found: " + filePath);
            }
            try {
                String content = Files.readString(filePath, StandardCharsets.UTF_8);
                sections.add(new SourceSection(lang, filePath.getFileName().toString(), content));
            } catch (IOException ex) {
                throw new IllegalArgumentException("Failed to read local Notepad file: " + filePath, ex);
            }
        }

        if (sections.stream().allMatch(s -> s.content().isBlank())) {
            throw new IllegalArgumentException(
                    "Notepad file is empty. Write your solution and press Ctrl+S in Notepad before uploading PDF.");
        }

        String pdfName = buildPdfName(question, request.stage(), langs);
        byte[] pdfBytes = buildPdfBytes(question, request.stage(), sections);

        String folderId = driveFolderIds.getOrDefault(question.getStepNo(), "");
        if (folderId == null || folderId.isBlank()) {
            throw new IllegalArgumentException("Missing Google Drive folder ID for Step " + question.getStepNo());
        }

        String accessToken = mintAccessToken();
        String webViewLink = uploadPdfToDrive(pdfName, folderId.trim(), pdfBytes, accessToken);

        question.setDriveFolderUrl(webViewLink);
        questionRepository.save(question);

        return new PdfUploadResponse(pdfName, webViewLink);
    }

    public Path resolveLocalNotepadPath(
            Question question,
            QuestionAttempt.Language language,
            QuestionAttempt.Stage stage) {
        String stepFolder = STEP_FOLDERS.getOrDefault(question.getStepNo(), "step" + question.getStepNo());
        String lcFolder = "LC" + padLeetcodeNo(question.getLeetcodeNo()) + "_" + cleanTitle(question.getTitle());
        String fileName = stage.getFilePrefix() + "." + language.getExtension();
        return Path.of(practiceRoot, stepFolder, lcFolder, language.getFolder(), fileName);
    }

    public String buildPdfName(
            Question question,
            QuestionAttempt.Stage stage,
            EnumSet<QuestionAttempt.Language> languages) {
        String langTag = (languages.size() > 1)
                ? "BOTH"
                : languages.iterator().next().name();
        return "LC" + padLeetcodeNo(question.getLeetcodeNo()) + "_"
                + cleanTitle(question.getTitle()) + "_"
                + stage.name() + "_" + langTag + ".pdf";
    }

    public byte[] buildPdfBytes(Question question, QuestionAttempt.Stage stage, List<SourceSection> sections) {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDType1Font headerFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font metaFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font codeFont = new PDType1Font(Standard14Fonts.FontName.COURIER);

            float margin = 44f;
            float leading = 13.5f;
            float fontSize = 9.5f;
            int maxCharsPerLine = 86;

            List<String> wrappedLines = new ArrayList<>();
            for (SourceSection section : sections) {
                wrappedLines.add("=== " + section.language().name() + " (" + section.fileName() + ") ===");
                for (String rawLine : section.content().split("\\R", -1)) {
                    String clean = sanitizeForPdf(rawLine.replace("\t", "    "));
                    if (clean.isEmpty()) {
                        wrappedLines.add("");
                    } else {
                        for (int i = 0; i < clean.length(); i += maxCharsPerLine) {
                            wrappedLines.add(clean.substring(i, Math.min(clean.length(), i + maxCharsPerLine)));
                        }
                    }
                }
                wrappedLines.add("");
            }

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(doc, page);

            float y = page.getMediaBox().getHeight() - margin;
            String titleLine = sanitizeForPdf(
                    "LC " + padLeetcodeNo(question.getLeetcodeNo()) + " - " + question.getTitle());
            String metaLine = sanitizeForPdf(
                    "Stage: " + stage.name()
                            + "  |  Step " + question.getStepNo()
                            + "  |  Pattern: " + question.getPatternGroup()
                            + "  |  Date (IST): " + LocalDate.now(IST_ZONE));

            cs.beginText();
            cs.setFont(headerFont, 13f);
            cs.newLineAtOffset(margin, y);
            cs.showText(titleLine);
            cs.endText();
            y -= 18f;

            cs.beginText();
            cs.setFont(metaFont, 9.5f);
            cs.newLineAtOffset(margin, y);
            cs.showText(metaLine);
            cs.endText();
            y -= 18f;

            cs.moveTo(margin, y);
            cs.lineTo(page.getMediaBox().getWidth() - margin, y);
            cs.stroke();
            y -= 18f;

            for (String line : wrappedLines) {
                if (y < margin + leading) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    y = page.getMediaBox().getHeight() - margin;
                }
                cs.beginText();
                cs.setFont(codeFont, fontSize);
                cs.newLineAtOffset(margin, y);
                cs.showText(line);
                cs.endText();
                y -= leading;
            }

            cs.close();
            doc.save(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate PDF document", ex);
        }
    }

    private String mintAccessToken() {
        if (isBlank(clientId) || isBlank(clientSecret) || isBlank(refreshToken)) {
            throw new IllegalArgumentException(
                    "Google Drive OAuth credentials (GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET, GOOGLE_REFRESH_TOKEN) are not configured.");
        }

        String form = "client_id=" + urlEncode(clientId.trim())
                + "&client_secret=" + urlEncode(clientSecret.trim())
                + "&refresh_token=" + urlEncode(refreshToken.trim())
                + "&grant_type=refresh_token";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OAUTH_TOKEN_URL))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Google OAuth token exchange failed (" + response.statusCode() + "): " + response.body());
            }
            JsonNode json = objectMapper.readTree(response.body());
            String token = json.path("access_token").asText("");
            if (token.isBlank()) {
                throw new IllegalStateException("Google OAuth response did not contain access_token");
            }
            return token;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while requesting Google OAuth access token", ex);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to contact Google OAuth token endpoint", ex);
        }
    }

    private String uploadPdfToDrive(String pdfName, String folderId, byte[] pdfBytes, String accessToken) {
        String boundary = "----DsaTrackerBoundary" + UUID.randomUUID().toString().replace("-", "");
        try {
            Map<String, Object> metadata = new LinkedHashMap<>();
            metadata.put("name", pdfName);
            metadata.put("parents", List.of(folderId));
            String metadataJson = objectMapper.writeValueAsString(metadata);

            ByteArrayOutputStream body = new ByteArrayOutputStream();
            body.write(("--" + boundary + "\r\n"
                    + "Content-Type: application/json; charset=UTF-8\r\n\r\n"
                    + metadataJson + "\r\n"
                    + "--" + boundary + "\r\n"
                    + "Content-Type: application/pdf\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            body.write(pdfBytes);
            body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(DRIVE_UPLOAD_URL))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "multipart/related; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Google Drive upload failed (" + response.statusCode() + "): " + response.body());
            }
            JsonNode json = objectMapper.readTree(response.body());
            String webViewLink = json.path("webViewLink").asText("");
            if (webViewLink.isBlank()) {
                String fileId = json.path("id").asText("");
                webViewLink = "https://drive.google.com/file/d/" + fileId + "/view";
            }
            return webViewLink;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while uploading PDF to Google Drive", ex);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to upload PDF to Google Drive", ex);
        }
    }

    private static String padLeetcodeNo(Integer leetcodeNo) {
        return String.format("%04d", leetcodeNo == null ? 0 : leetcodeNo);
    }

    private static String cleanTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Problem";
        }
        String cleaned = title.replaceAll("[^a-zA-Z0-9]+", "_").replaceAll("^_+|_+$", "");
        return cleaned.isEmpty() ? "Problem" : cleaned;
    }

    private static String sanitizeForPdf(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch >= 32 && ch <= 126) {
                sb.append(ch);
            } else if (ch >= 160 && ch <= 255) {
                sb.append(ch);
            } else {
                sb.append(' ');
            }
        }
        return sb.toString();
    }

    private static String normalizePracticeRoot(String root) {
        if (root == null || root.isBlank()) {
            return "C:\\DSA-Practice";
        }
        String normalized = root.trim();
        if (normalized.length() >= 3 && normalized.charAt(1) == ':'
                && normalized.charAt(2) != '\\' && normalized.charAt(2) != '/') {
            normalized = normalized.substring(0, 2) + "\\" + normalized.substring(2);
        }
        return normalized.replaceAll("[\\\\/]+$", "");
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record SourceSection(QuestionAttempt.Language language, String fileName, String content) {
    }
}
