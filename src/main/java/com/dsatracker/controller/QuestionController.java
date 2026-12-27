package com.dsatracker.controller;

import com.dsatracker.dto.CalendarEventDto;
import com.dsatracker.dto.Day0Request;
import com.dsatracker.dto.NoteUpdateRequest;
import com.dsatracker.dto.PdfUploadRequest;
import com.dsatracker.dto.PdfUploadResponse;
import com.dsatracker.dto.QuestionDto;
import com.dsatracker.dto.Step4DiagnosticDto;
import com.dsatracker.dto.TakeReminderRequest;
import com.dsatracker.model.QuestionAttempt;
import com.dsatracker.model.RoadmapStep;
import com.dsatracker.service.DrivePdfUploadService;
import com.dsatracker.service.QuestionService;
import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class QuestionController {

    private final QuestionService questionService;
    private final DrivePdfUploadService drivePdfUploadService;

    public QuestionController(
            QuestionService questionService,
            DrivePdfUploadService drivePdfUploadService) {
        this.questionService = questionService;
        this.drivePdfUploadService = drivePdfUploadService;
    }

    @GetMapping("/steps")
    public List<RoadmapStep> getSteps() {
        return questionService.getAllSteps();
    }

    @GetMapping("/questions")
    public List<QuestionDto> getQuestions(
            @RequestParam(required = false) String track,
            @RequestParam(required = false) Integer step,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q) {
        return questionService.getQuestions(track, step, difficulty, status, q);
    }

    @GetMapping("/step4/diagnostic")
    public Step4DiagnosticDto getStep4Diagnostic() {
        return questionService.getStep4Diagnostic();
    }

    @GetMapping("/questions/{id}/attempts")
    public List<QuestionAttempt> getAttempts(@PathVariable Integer id) {
        return questionService.getAttempts(id);
    }

    @PostMapping("/questions/{id}/day0")
    public QuestionDto markDay0(@PathVariable Integer id, @Valid @RequestBody Day0Request request) {
        return questionService.markDay0(id, request);
    }

    @PostMapping("/questions/{id}/take-reminder")
    public QuestionDto takeReminder(@PathVariable Integer id, @Valid @RequestBody TakeReminderRequest request) {
        return questionService.takeReminder(id, request);
    }

    @PatchMapping("/questions/{id}/note")
    public QuestionDto updateNote(@PathVariable Integer id, @RequestBody NoteUpdateRequest request) {
        return questionService.updateNote(id, request);
    }

    @PostMapping("/questions/{id}/upload-pdf")
    public PdfUploadResponse uploadPdf(@PathVariable Integer id, @Valid @RequestBody PdfUploadRequest request) {
        return drivePdfUploadService.convertAndUpload(id, request);
    }

    @GetMapping("/reminders/calendar")
    public List<CalendarEventDto> getCalendarEvents(@RequestParam(required = false) String month) {
        YearMonth ym = (month != null && !month.isBlank()) ? YearMonth.parse(month.trim()) : null;
        return questionService.getCalendarEvents(ym);
    }
}
