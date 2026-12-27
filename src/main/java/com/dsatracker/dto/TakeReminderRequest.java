package com.dsatracker.dto;

import com.dsatracker.model.QuestionAttempt;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record TakeReminderRequest(
        @NotNull QuestionAttempt.Stage type,
        @NotEmpty List<QuestionAttempt.Language> languages
) {
}
