package com.dsatracker.dto;

import java.util.List;

public record Step4DiagnosticDto(
        int totalCount,
        long solvedCount,
        boolean allSolved,
        List<QuestionDto> questions
) {
}
