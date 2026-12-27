package com.dsatracker.service;

import com.dsatracker.dto.PlaylistSummaryDto;
import com.dsatracker.model.Playlist;
import com.dsatracker.model.PlaylistLecture;
import com.dsatracker.model.Track;
import com.dsatracker.repository.PlaylistLectureRepository;
import com.dsatracker.repository.PlaylistRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistLectureRepository lectureRepository;

    public PlaylistService(PlaylistRepository playlistRepository, PlaylistLectureRepository lectureRepository) {
        this.playlistRepository = playlistRepository;
        this.lectureRepository = lectureRepository;
    }

    public List<PlaylistSummaryDto> getAllPlaylists(String track) {
        List<Playlist> playlists;
        if (track != null && !track.isBlank() && !"ALL".equalsIgnoreCase(track)) {
            Track parsedTrack = Track.valueOf(track.trim().toUpperCase(Locale.ROOT));
            playlists = playlistRepository.findByTrackOrderByStepNoAscIdAsc(parsedTrack);
        } else {
            playlists = playlistRepository.findAllByOrderByStepNoAscIdAsc();
        }

        return playlists.stream()
                .map(p -> PlaylistSummaryDto.from(
                        p,
                        lectureRepository.countByPlaylistIdAndStatusNot(
                                p.getId(), PlaylistLecture.LectureStatus.SKIP_PRIVATE),
                        lectureRepository.countByPlaylistIdAndStatusNotAndCompletedTrue(
                                p.getId(), PlaylistLecture.LectureStatus.SKIP_PRIVATE)))
                .toList();
    }

    public List<PlaylistLecture> getLectures(Integer playlistId) {
        if (!playlistRepository.existsById(playlistId)) {
            throw new EntityNotFoundException("Playlist not found: " + playlistId);
        }
        return lectureRepository.findByPlaylistIdOrderByIdAsc(playlistId);
    }

    @Transactional
    public PlaylistLecture toggleLecture(Integer playlistId, Integer lectureId, Boolean completed) {
        PlaylistLecture lecture = lectureRepository.findByIdAndPlaylistId(lectureId, playlistId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Lecture " + lectureId + " not found for playlist " + playlistId));

        if (lecture.getStatus() == PlaylistLecture.LectureStatus.SKIP_PRIVATE) {
            throw new IllegalArgumentException("Private lectures (SKIP_PRIVATE) are locked and cannot be toggled.");
        }

        boolean nextCompleted = (completed != null) ? completed : !lecture.isCompleted();
        lecture.setCompleted(nextCompleted);
        lecture.setCompletedAt(nextCompleted ? Instant.now() : null);
        return lectureRepository.save(lecture);
    }
}
