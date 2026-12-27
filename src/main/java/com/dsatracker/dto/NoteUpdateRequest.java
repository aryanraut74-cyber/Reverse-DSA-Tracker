package com.dsatracker.dto;

public record NoteUpdateRequest(
        String noteChoice,
        String noteChanges,
        String noteStop,
        String noteGotcha,
        String driveFolderUrl
) {
}
