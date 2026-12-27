package com.dsatracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "playlists")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "step_no", nullable = false)
    private Integer stepNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "enum('MAIN','OPTIONAL','WEEKEND')")
    private Track track;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, length = 80)
    private String creator;

    @Column(name = "total_videos", nullable = false)
    private Integer totalVideos;

    @Column(name = "duration_label", nullable = false, length = 40)
    private String durationLabel;

    @Column(name = "playlist_url", length = 500)
    private String playlistUrl;

    @Column(name = "language_note", length = 160)
    private String languageNote;

    @Column(name = "skip_note", length = 255)
    private String skipNote;

    public Playlist() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getStepNo() {
        return stepNo;
    }

    public void setStepNo(Integer stepNo) {
        this.stepNo = stepNo;
    }

    public Track getTrack() {
        return track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public Integer getTotalVideos() {
        return totalVideos;
    }

    public void setTotalVideos(Integer totalVideos) {
        this.totalVideos = totalVideos;
    }

    public String getDurationLabel() {
        return durationLabel;
    }

    public void setDurationLabel(String durationLabel) {
        this.durationLabel = durationLabel;
    }

    public String getPlaylistUrl() {
        return playlistUrl;
    }

    public void setPlaylistUrl(String playlistUrl) {
        this.playlistUrl = playlistUrl;
    }

    public String getLanguageNote() {
        return languageNote;
    }

    public void setLanguageNote(String languageNote) {
        this.languageNote = languageNote;
    }

    public String getSkipNote() {
        return skipNote;
    }

    public void setSkipNote(String skipNote) {
        this.skipNote = skipNote;
    }
}
