package com.dsatracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "playlist_lectures")
public class PlaylistLecture {

    public enum LectureStatus {
        ACTIVE,
        SKIP_PRIVATE,
        DEFER_AFTER_STEP2,
        ROUND_2
    }

    public enum LangTag {
        BOTH,
        JAVA,
        CPP
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "playlist_id", nullable = false)
    private Integer playlistId;

    @Column(name = "lecture_code", nullable = false, length = 16)
    private String lectureCode;

    @Column(nullable = false, length = 140)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "enum('ACTIVE','SKIP_PRIVATE','DEFER_AFTER_STEP2','ROUND_2')")
    private LectureStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "lang_tag", nullable = false, columnDefinition = "enum('BOTH','JAVA','CPP')")
    private LangTag langTag;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "completed_at")
    private Instant completedAt;

    public PlaylistLecture() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPlaylistId() {
        return playlistId;
    }

    public void setPlaylistId(Integer playlistId) {
        this.playlistId = playlistId;
    }

    public String getLectureCode() {
        return lectureCode;
    }

    public void setLectureCode(String lectureCode) {
        this.lectureCode = lectureCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LectureStatus getStatus() {
        return status;
    }

    public void setStatus(LectureStatus status) {
        this.status = status;
    }

    public LangTag getLangTag() {
        return langTag;
    }

    public void setLangTag(LangTag langTag) {
        this.langTag = langTag;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
