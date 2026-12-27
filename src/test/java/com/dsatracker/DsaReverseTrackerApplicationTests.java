package com.dsatracker;

import com.dsatracker.dto.PlaylistSummaryDto;
import com.dsatracker.dto.Step4DiagnosticDto;
import com.dsatracker.model.Question;
import com.dsatracker.model.QuestionAttempt;
import com.dsatracker.repository.PlaylistLectureRepository;
import com.dsatracker.repository.PlaylistRepository;
import com.dsatracker.repository.QuestionRepository;
import com.dsatracker.repository.RoadmapStepRepository;
import com.dsatracker.service.DrivePdfUploadService;
import com.dsatracker.service.PlaylistService;
import com.dsatracker.service.QuestionService;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DsaReverseTrackerApplicationTests {

    @Autowired
    private RoadmapStepRepository stepRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private PlaylistLectureRepository lectureRepository;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private DrivePdfUploadService drivePdfUploadService;

    @Test
    void hibernateValidatesAllFiveTiDbTablesAndSeededCounts() {
        assertEquals(6, stepRepository.count());
        assertEquals(110, questionRepository.count());
        assertEquals(15, playlistRepository.count());
        assertEquals(370, lectureRepository.count());

        Step4DiagnosticDto diagnostic = questionService.getStep4Diagnostic();
        assertEquals(3, diagnostic.totalCount());
        assertEquals(List.of(322, 416, 1143),
                diagnostic.questions().stream().map(q -> q.leetcodeNo()).toList());

        List<PlaylistSummaryDto> playlists = playlistService.getAllPlaylists(null);
        assertEquals(15, playlists.size());
        assertTrue(playlists.stream().allMatch(p -> p.activeCount() >= p.watchedCount()));
    }

    @Test
    void buildsJavaAndCppBlankEditorAttemptPaths() {
        assertEquals(
                "C:\\DSA-Practice\\step1\\LC322\\java\\Day0.java",
                questionService.buildAttemptFilePath(1, 322, QuestionAttempt.Language.JAVA, QuestionAttempt.Stage.DAY0));
        assertEquals(
                "C:\\DSA-Practice\\step6\\LC217\\cpp\\Day14.cpp",
                questionService.buildAttemptFilePath(6, 217, QuestionAttempt.Language.CPP, QuestionAttempt.Stage.DAY14));
        assertEquals("java/Day2.java", questionService.buildAttemptFileName(QuestionAttempt.Language.JAVA, QuestionAttempt.Stage.DAY2));
        assertEquals("cpp/Day14.cpp", questionService.buildAttemptFileName(QuestionAttempt.Language.CPP, QuestionAttempt.Stage.DAY14));
    }

    @Test
    void buildsDrivePdfPathsNamesAndBytes() {
        Question q = new Question();
        q.setStepNo(1);
        q.setLeetcodeNo(322);
        q.setTitle("Coin Change");
        q.setPatternGroup("Unbounded Knapsack");

        Path javaPath = drivePdfUploadService.resolveLocalNotepadPath(
                q, QuestionAttempt.Language.JAVA, QuestionAttempt.Stage.DAY0);
        assertEquals(
                Path.of("C:\\DSA-Practice\\step1-dp\\LC0322_Coin_Change\\java\\Day0.java"),
                javaPath);

        assertEquals(
                "LC0322_Coin_Change_DAY0_JAVA.pdf",
                drivePdfUploadService.buildPdfName(q, QuestionAttempt.Stage.DAY0, EnumSet.of(QuestionAttempt.Language.JAVA)));
        assertEquals(
                "LC0322_Coin_Change_DAY2_BOTH.pdf",
                drivePdfUploadService.buildPdfName(q, QuestionAttempt.Stage.DAY2, EnumSet.of(QuestionAttempt.Language.JAVA, QuestionAttempt.Language.CPP)));

        byte[] pdfBytes = drivePdfUploadService.buildPdfBytes(
                q,
                QuestionAttempt.Stage.DAY0,
                List.of(new DrivePdfUploadService.SourceSection(
                        QuestionAttempt.Language.JAVA,
                        "Day0.java",
                        "class Solution {\n\tpublic int coinChange(int[] coins, int amount) {\n\t\treturn 0;\n\t}\n}")));
        String header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
        assertEquals("%PDF-", header);
    }
}
