package com.dsatracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "roadmap_steps")
public class RoadmapStep {

    @Id
    @Column(name = "step_no", nullable = false)
    private Integer stepNo;

    @Column(nullable = false, length = 80)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "enum('MAIN','OPTIONAL','WEEKEND')")
    private Track track;

    @Column(name = "target_weeks", nullable = false, length = 30)
    private String targetWeeks;

    public RoadmapStep() {
    }

    public Integer getStepNo() {
        return stepNo;
    }

    public void setStepNo(Integer stepNo) {
        this.stepNo = stepNo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Track getTrack() {
        return track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    public String getTargetWeeks() {
        return targetWeeks;
    }

    public void setTargetWeeks(String targetWeeks) {
        this.targetWeeks = targetWeeks;
    }
}
