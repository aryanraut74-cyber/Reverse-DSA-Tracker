package com.dsatracker.service;

import com.dsatracker.dto.CalendarEventDto;
import com.dsatracker.dto.Day0Request;
import com.dsatracker.dto.NoteUpdateRequest;
import com.dsatracker.dto.QuestionDto;
import com.dsatracker.dto.Step4DiagnosticDto;
import com.dsatracker.dto.TakeReminderRequest;
import com.dsatracker.model.Question;
import com.dsatracker.model.QuestionAttempt;
import com.dsatracker.model.RoadmapStep;
import com.dsatracker.model.Track;
import com.dsatracker.repository.QuestionAttemptRepository;
import com.dsatracker.repository.QuestionRepository;
import com.dsatracker.repository.RoadmapStepRepository;
import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuestionService {

    private static final Logger log = LoggerFactory.getLogger(QuestionService.class);
    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final List<Integer> STEP4_DIAGNOSTIC_LC_NUMBERS = List.of(416, 322, 1143);
    private static final Map<Integer, String> STEP_FOLDERS = Map.of(
            1, "step1-dp",
            2, "step2-trees",
            3, "step3-graphs",
            4, "step4-dp-repair",
            5, "step5-arrays-bs-sw",
            6, "step6-weekend"
    );

    private final QuestionRepository questionRepository;
    private final QuestionAttemptRepository attemptRepository;
    private final RoadmapStepRepository stepRepository;
    private final String practiceRoot;

    public QuestionService(
            QuestionRepository questionRepository,
            QuestionAttemptRepository attemptRepository,
            RoadmapStepRepository stepRepository,
            @Value("${dsa.practice.root:C:\\DSA-Practice}") String practiceRoot) {
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.stepRepository = stepRepository;
        this.practiceRoot = normalizePracticeRoot(practiceRoot);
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

    public List<RoadmapStep> getAllSteps() {
        return stepRepository.findAllByOrderByStepNoAsc();
    }

    public List<QuestionDto> getQuestions(
            String track,
            Integer step,
            String difficulty,
            String status,
            String query) {
        if (step != null && (step < 1 || step > 6)) {
            throw new IllegalArgumentException("Only Steps 1-6 are tracked (Step 0 is excluded).");
        }

        Track trackFilter = parseTrackFilter(track);
        String difficultyFilter = normalizeBlank(difficulty);
        String statusFilter = normalizeBlank(status);
        String searchQuery = normalizeBlank(query);
        LocalDate today = LocalDate.now(IST_ZONE);

        Map<Integer, Track> stepTrackMap = loadStepTrackMap();
        List<Question> questions = (step != null)
                ? questionRepository.findByStepNoOrderByLeetcodeNoAsc(step)
                : questionRepository.findAllByOrderByStepNoAscLeetcodeNoAsc();

        Map<Integer, Set<QuestionAttempt.Language>> attemptLangsByQuestion = loadAttemptLanguagesByQuestion();

        return questions.stream()
                .filter(q -> trackFilter == null || stepTrackMap.get(q.getStepNo()) == trackFilter)
                .filter(q -> difficultyFilter == null
                        || q.getDifficulty().name().equalsIgnoreCase(difficultyFilter))
                .filter(q -> matchesStatus(q, statusFilter, today))
                .filter(q -> matchesSearch(q, searchQuery))
                .map(q -> toDto(q, stepTrackMap.get(q.getStepNo()), attemptLangsByQuestion))
                .toList();
    }

    public Step4DiagnosticDto getStep4Diagnostic() {
        Map<Integer, Track> stepTrackMap = loadStepTrackMap();
        Map<Integer, Set<QuestionAttempt.Language>> attemptLangsByQuestion = loadAttemptLanguagesByQuestion();

        List<QuestionDto> diagnostics = questionRepository
                .findByLeetcodeNoInOrderByLeetcodeNoAsc(STEP4_DIAGNOSTIC_LC_NUMBERS)
                .stream()
                .map(q -> toDto(q, stepTrackMap.get(q.getStepNo()), attemptLangsByQuestion))
                .toList();

        long solvedCount = diagnostics.stream()
                .filter(q -> q.solvedAt() != null)
                .count();

        return new Step4DiagnosticDto(
                diagnostics.size(),
                solvedCount,
                !diagnostics.isEmpty() && solvedCount == diagnostics.size(),
                diagnostics
        );
    }

    public List<QuestionAttempt> getAttempts(Integer questionId) {
        return attemptRepository.findByQuestionIdOrderByCompletedAtDesc(questionId);
    }

    @Transactional
    public QuestionDto markDay0(Integer questionId, Day0Request request) {
        Question q = getQuestionOrThrow(questionId);
        LocalDate solvedAt = request.date() != null ? request.date() : LocalDate.now(IST_ZONE);

        q.setSolvedAt(solvedAt);
        q.setDay2Due(solvedAt.plusDays(2));
        q.setDay14Due(solvedAt.plusDays(14));
        q.setDay2Done(false);
        q.setDay14Done(false);

        Question saved = questionRepository.save(q);
        recordAttempts(saved.getId(), QuestionAttempt.Stage.DAY0, request.languages());
        createAndOpenNotepadFiles(saved, QuestionAttempt.Stage.DAY0, request.languages());

        return toSingleDto(saved);
    }

    @Transactional
    public QuestionDto takeReminder(Integer questionId, TakeReminderRequest request) {
        if (request.type() != QuestionAttempt.Stage.DAY2 && request.type() != QuestionAttempt.Stage.DAY14) {
            throw new IllegalArgumentException("Reminder type must be DAY2 or DAY14.");
        }

        Question q = getQuestionOrThrow(questionId);
        if (request.type() == QuestionAttempt.Stage.DAY2) {
            q.setDay2Done(true);
        } else {
            q.setDay14Done(true);
        }

        Question saved = questionRepository.save(q);
        recordAttempts(saved.getId(), request.type(), request.languages());
        createAndOpenNotepadFiles(saved, request.type(), request.languages());

        return toSingleDto(saved);
    }

    @Transactional
    public QuestionDto updateNote(Integer questionId, NoteUpdateRequest request) {
        Question q = getQuestionOrThrow(questionId);
        q.setNoteChoice(request.noteChoice());
        q.setNoteChanges(request.noteChanges());
        q.setNoteStop(request.noteStop());
        q.setNoteGotcha(request.noteGotcha());
        if (request.driveFolderUrl() != null) {
            q.setDriveFolderUrl(request.driveFolderUrl().isBlank() ? null : request.driveFolderUrl().trim());
        }
        Question saved = questionRepository.save(q);
        return toSingleDto(saved);
    }

    public List<CalendarEventDto> getCalendarEvents(YearMonth month) {
        YearMonth targetMonth = month != null ? month : YearMonth.now(IST_ZONE);
        LocalDate start = targetMonth.atDay(1);
        LocalDate end = targetMonth.atEndOfMonth();

        Map<Integer, Track> stepTrackMap = loadStepTrackMap();
        List<Question> solvedQuestions = questionRepository.findBySolvedAtNotNullOrderBySolvedAtAsc();
        List<CalendarEventDto> events = new ArrayList<>();

        for (Question q : solvedQuestions) {
            Track track = stepTrackMap.get(q.getStepNo());
            addIfInRange(events, q.getSolvedAt(), start, end, q, track, "DAY0", true);
            addIfInRange(events, q.getDay2Due(), start, end, q, track, "+2d", q.isDay2Done());
            addIfInRange(events, q.getDay14Due(), start, end, q, track, "+2w", q.isDay14Done());
        }

        events.sort(Comparator.comparing(CalendarEventDto::date)
                .thenComparing(CalendarEventDto::leetcodeNo));
        return events;
    }

    public String buildAttemptFileName(QuestionAttempt.Language language, QuestionAttempt.Stage stage) {
        return language.getFolder() + "/" + stage.getFilePrefix() + "." + language.getExtension();
    }

    public String buildAttemptFilePath(
            Integer stepNo,
            Integer leetcodeNo,
            QuestionAttempt.Language language,
            QuestionAttempt.Stage stage) {
        return buildAttemptFilePath(stepNo, leetcodeNo, "Problem", language, stage);
    }

    public String buildAttemptFilePath(
            Integer stepNo,
            Integer leetcodeNo,
            String title,
            QuestionAttempt.Language language,
            QuestionAttempt.Stage stage) {
        String stepFolder = STEP_FOLDERS.getOrDefault(stepNo, "step" + stepNo);
        String paddedLc = String.format("%04d", leetcodeNo == null ? 0 : leetcodeNo);
        String lcFolder = "LC" + paddedLc + "_" + cleanTitle(title);
        String fileName = stage.getFilePrefix() + "." + language.getExtension();
        return Path.of(practiceRoot, stepFolder, lcFolder, language.getFolder(), fileName).toString();
    }

    private void createAndOpenNotepadFiles(
            Question q,
            QuestionAttempt.Stage stage,
            List<QuestionAttempt.Language> languages) {
        boolean isWindows = System.getProperty("os.name", "")
                .toLowerCase(Locale.ROOT)
                .contains("win");
        for (QuestionAttempt.Language language : EnumSet.copyOf(languages)) {
            Path filePath = Path.of(buildAttemptFilePath(
                    q.getStepNo(), q.getLeetcodeNo(), q.getTitle(), language, stage));
            String absPath = filePath.toAbsolutePath().normalize().toString();
            try {
                Files.createDirectories(filePath.getParent());
                if (Files.notExists(filePath)) {
                    Files.createFile(filePath);
                }
                if (isWindows) {
                    new ProcessBuilder("cmd.exe", "/c", "start", "\"\"", "notepad.exe", absPath).start();
                    log.info("Opened Notepad for {}", absPath);
                }
            } catch (IOException ex) {
                log.warn("Failed to open Notepad for {}", absPath, ex);
            }
        }
    }

    private static String cleanTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Problem";
        }
        String cleaned = title.replaceAll("[^a-zA-Z0-9]+", "_").replaceAll("^_+|_+$", "");
        return cleaned.isEmpty() ? "Problem" : cleaned;
    }

    private void recordAttempts(
            Integer questionId,
            QuestionAttempt.Stage stage,
            List<QuestionAttempt.Language> languages) {
        Instant now = Instant.now();
        for (QuestionAttempt.Language language : EnumSet.copyOf(languages)) {
            QuestionAttempt attempt = new QuestionAttempt();
            attempt.setQuestionId(questionId);
            attempt.setStage(stage);
            attempt.setLanguage(language);
            attempt.setFileName(buildAttemptFileName(language, stage));
            attempt.setCompletedAt(now);
            attemptRepository.save(attempt);
        }
    }

    private QuestionDto toSingleDto(Question q) {
        Track track = stepRepository.findById(q.getStepNo())
                .map(RoadmapStep::getTrack)
                .orElse(null);
        Set<QuestionAttempt.Language> langs = attemptRepository
                .findByQuestionIdOrderByCompletedAtDesc(q.getId())
                .stream()
                .map(QuestionAttempt::getLanguage)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(QuestionAttempt.Language.class)));
        return QuestionDto.from(
                q,
                track,
                langs.contains(QuestionAttempt.Language.JAVA),
                langs.contains(QuestionAttempt.Language.CPP));
    }

    private QuestionDto toDto(
            Question q,
            Track track,
            Map<Integer, Set<QuestionAttempt.Language>> attemptLangsByQuestion) {
        Set<QuestionAttempt.Language> langs = attemptLangsByQuestion.getOrDefault(
                q.getId(), EnumSet.noneOf(QuestionAttempt.Language.class));
        return QuestionDto.from(
                q,
                track,
                langs.contains(QuestionAttempt.Language.JAVA),
                langs.contains(QuestionAttempt.Language.CPP));
    }

    private Map<Integer, Track> loadStepTrackMap() {
        return stepRepository.findAllByOrderByStepNoAsc().stream()
                .collect(Collectors.toMap(RoadmapStep::getStepNo, RoadmapStep::getTrack));
    }

    private Map<Integer, Set<QuestionAttempt.Language>> loadAttemptLanguagesByQuestion() {
        Map<Integer, Set<QuestionAttempt.Language>> map = new HashMap<>();
        for (QuestionAttempt attempt : attemptRepository.findAll()) {
            map.computeIfAbsent(attempt.getQuestionId(), k -> EnumSet.noneOf(QuestionAttempt.Language.class))
                    .add(attempt.getLanguage());
        }
        return map;
    }

    private Track parseTrackFilter(String track) {
        String normalized = normalizeBlank(track);
        if (normalized == null || "ALL".equalsIgnoreCase(normalized)) {
            return null;
        }
        try {
            return Track.valueOf(normalized.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid track filter: " + track);
        }
    }

    private boolean matchesStatus(Question q, String statusFilter, LocalDate today) {
        if (statusFilter == null || "ALL".equalsIgnoreCase(statusFilter)) {
            return true;
        }
        return switch (statusFilter.toUpperCase(Locale.ROOT)) {
            case "UNSOLVED" -> q.getSolvedAt() == null;
            case "DUE_DAY2" -> q.getSolvedAt() != null && !q.isDay2Done()
                    && q.getDay2Due() != null && !q.getDay2Due().isAfter(today);
            case "DUE_DAY14" -> q.getSolvedAt() != null && !q.isDay14Done()
                    && q.getDay14Due() != null && !q.getDay14Due().isAfter(today);
            default -> throw new IllegalArgumentException("Invalid status filter: " + statusFilter);
        };
    }

    private boolean matchesSearch(Question q, String searchQuery) {
        if (searchQuery == null) {
            return true;
        }
        String needle = searchQuery.toLowerCase(Locale.ROOT);
        return containsIgnoreCase(String.valueOf(q.getLeetcodeNo()), needle)
                || containsIgnoreCase(q.getTitle(), needle)
                || containsIgnoreCase(q.getPatternGroup(), needle)
                || containsIgnoreCase(q.getLectureRef(), needle)
                || containsIgnoreCase(q.getWeekendTarget(), needle)
                || containsIgnoreCase(q.getCallout(), needle);
    }

    private boolean containsIgnoreCase(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private String normalizeBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private void addIfInRange(
            List<CalendarEventDto> events,
            LocalDate date,
            LocalDate start,
            LocalDate end,
            Question q,
            Track track,
            String eventType,
            boolean completed) {
        if (date == null) {
            return;
        }
        if (!date.isBefore(start) && !date.isAfter(end)) {
            events.add(new CalendarEventDto(
                    date,
                    q.getId(),
                    q.getLeetcodeNo(),
                    q.getTitle(),
                    q.getStepNo(),
                    track,
                    q.getPatternGroup(),
                    eventType,
                    completed
            ));
        }
    }

    private Question getQuestionOrThrow(Integer questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Question not found: " + questionId));
    }
}
