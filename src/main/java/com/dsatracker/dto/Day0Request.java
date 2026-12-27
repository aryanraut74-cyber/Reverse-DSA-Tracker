package com.dsatracker.dto;

import com.dsatracker.model.QuestionAttempt;
import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDate;
import java.util.List;

public record Day0Request(
        LocalDate date,
        @NotEmpty List<QuestionAttempt.Language> languages
) {
}
