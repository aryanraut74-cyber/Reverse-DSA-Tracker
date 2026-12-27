package com.dsatracker.dto;

import com.dsatracker.model.Question;
import com.dsatracker.model.Track;
import java.time.LocalDate;

public record QuestionDto(
        Integer id,
        Integer stepNo,
        Track track,
        Integer leetcodeNo,
        String title,
        String patternGroup,
        String lectureRef,
        String weekendTarget,
        Question.Difficulty difficulty,
        String callout,
        String driveFolderUrl,
        LocalDate solvedAt,
        LocalDate day2Due,
        boolean day2Done,
        LocalDate day14Due,
        boolean day14Done,
        String noteChoice,
        String noteChanges,
        String noteStop,
        String noteGotcha,
        boolean javaAttempted,
        boolean cppAttempted
) {
    public static QuestionDto from(Question q, Track track, boolean javaAttempted, boolean cppAttempted) {
        return new QuestionDto(
                q.getId(),
                q.getStepNo(),
                track,
                q.getLeetcodeNo(),
                q.getTitle(),
                q.getPatternGroup(),
                q.getLectureRef(),
                q.getWeekendTarget(),
                q.getDifficulty(),
                q.getCallout(),
                q.getDriveFolderUrl(),
                q.getSolvedAt(),
                q.getDay2Due(),
                q.isDay2Done(),
                q.getDay14Due(),
                q.isDay14Done(),
                q.getNoteChoice(),
                q.getNoteChanges(),
                q.getNoteStop(),
                q.getNoteGotcha(),
                javaAttempted,
                cppAttempted
        );
    }
}
