package com.dsatracker.dto;

import com.dsatracker.model.Playlist;
import com.dsatracker.model.Track;

public record PlaylistSummaryDto(
        Integer id,
        Integer stepNo,
        Track track,
        String title,
        String creator,
        Integer totalVideos,
        long activeCount,
        long watchedCount,
        String durationLabel,
        String playlistUrl,
        String languageNote,
        String skipNote
) {
    public static PlaylistSummaryDto from(Playlist playlist, long activeCount, long watchedCount) {
        return new PlaylistSummaryDto(
                playlist.getId(),
                playlist.getStepNo(),
                playlist.getTrack(),
                playlist.getTitle(),
                playlist.getCreator(),
                playlist.getTotalVideos(),
                activeCount,
                watchedCount,
                playlist.getDurationLabel(),
                playlist.getPlaylistUrl(),
                playlist.getLanguageNote(),
                playlist.getSkipNote()
        );
    }
}
