package com.dsatracker.controller;

import com.dsatracker.repository.PlaylistLectureRepository;
import com.dsatracker.repository.PlaylistRepository;
import com.dsatracker.repository.QuestionAttemptRepository;
import com.dsatracker.repository.QuestionRepository;
import com.dsatracker.repository.RoadmapStepRepository;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final RoadmapStepRepository stepRepository;
    private final QuestionRepository questionRepository;
    private final QuestionAttemptRepository attemptRepository;
    private final PlaylistRepository playlistRepository;
    private final PlaylistLectureRepository lectureRepository;

    public ExportController(
            RoadmapStepRepository stepRepository,
            QuestionRepository questionRepository,
            QuestionAttemptRepository attemptRepository,
            PlaylistRepository playlistRepository,
            PlaylistLectureRepository lectureRepository) {
        this.stepRepository = stepRepository;
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.playlistRepository = playlistRepository;
        this.lectureRepository = lectureRepository;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> exportSnapshot() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("exportedAt", Instant.now().toString());
        payload.put("roadmap_steps", stepRepository.findAllByOrderByStepNoAsc());
        payload.put("questions", questionRepository.findAllByOrderByStepNoAscLeetcodeNoAsc());
        payload.put("question_attempts", attemptRepository.findAll());
        payload.put("playlists", playlistRepository.findAllByOrderByStepNoAscIdAsc());
        payload.put("playlist_lectures", lectureRepository.findAll());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"dsa-reverse-tracker-backup.json\"")
                .body(payload);
    }
}
