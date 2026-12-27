package com.dsatracker.dto;

import com.dsatracker.model.Track;
import java.time.LocalDate;

public record CalendarEventDto(
        LocalDate date,
        Integer questionId,
        Integer leetcodeNo,
        String title,
        Integer stepNo,
        Track track,
        String patternGroup,
        String eventType,
        boolean completed
) {
}
