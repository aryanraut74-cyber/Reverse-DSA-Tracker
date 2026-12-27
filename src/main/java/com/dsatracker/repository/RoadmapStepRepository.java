package com.dsatracker.repository;

import com.dsatracker.model.RoadmapStep;
import com.dsatracker.model.Track;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapStepRepository extends JpaRepository<RoadmapStep, Integer> {
    List<RoadmapStep> findAllByOrderByStepNoAsc();
    List<RoadmapStep> findByTrackOrderByStepNoAsc(Track track);
}
