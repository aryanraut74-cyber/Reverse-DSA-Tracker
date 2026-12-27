package com.dsatracker.dto;

import com.dsatracker.model.QuestionAttempt;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PdfUploadRequest(
        @NotNull QuestionAttempt.Stage stage,
        @NotEmpty List<QuestionAttempt.Language> languages
) {
}
