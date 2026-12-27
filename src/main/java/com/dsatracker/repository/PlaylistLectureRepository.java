package com.dsatracker.repository;

import com.dsatracker.model.PlaylistLecture;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistLectureRepository extends JpaRepository<PlaylistLecture, Integer> {
    List<PlaylistLecture> findByPlaylistIdOrderByIdAsc(Integer playlistId);
    Optional<PlaylistLecture> findByIdAndPlaylistId(Integer id, Integer playlistId);
    long countByPlaylistIdAndStatusNot(Integer playlistId, PlaylistLecture.LectureStatus status);
    long countByPlaylistIdAndStatusNotAndCompletedTrue(Integer playlistId, PlaylistLecture.LectureStatus status);
}
