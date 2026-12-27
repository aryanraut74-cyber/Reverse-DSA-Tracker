package com.dsatracker.repository;

import com.dsatracker.model.Playlist;
import com.dsatracker.model.Track;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistRepository extends JpaRepository<Playlist, Integer> {
    List<Playlist> findAllByOrderByStepNoAscIdAsc();
    List<Playlist> findByTrackOrderByStepNoAscIdAsc(Track track);
}
