package com.dsatracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "questions")
public class Question {

    public enum Difficulty {
        Easy,
        Medium,
        Hard
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "step_no", nullable = false)
    private Integer stepNo;

    @Column(name = "leetcode_no", nullable = false, unique = true)
    private Integer leetcodeNo;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(name = "pattern_group", nullable = false, length = 80)
    private String patternGroup;

    @Column(name = "lecture_ref", length = 60)
    private String lectureRef;

    @Column(name = "weekend_target", length = 40)
    private String weekendTarget;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "enum('Easy','Medium','Hard')")
    private Difficulty difficulty;

    @Column(length = 160)
    private String callout;

    @Column(name = "drive_folder_url", length = 500)
    private String driveFolderUrl;

    @Column(name = "solved_at")
    private LocalDate solvedAt;

    @Column(name = "day_2_due")
    private LocalDate day2Due;

    @Column(name = "day_2_done", nullable = false)
    private boolean day2Done;

    @Column(name = "day_14_due")
    private LocalDate day14Due;

    @Column(name = "day_14_done", nullable = false)
    private boolean day14Done;

    @Column(name = "note_choice", length = 255)
    private String noteChoice;

    @Column(name = "note_changes", length = 255)
    private String noteChanges;

    @Column(name = "note_stop", length = 255)
    private String noteStop;

    @Column(name = "note_gotcha", length = 255)
    private String noteGotcha;

    public Question() {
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

    public Integer getLeetcodeNo() {
        return leetcodeNo;
    }

    public void setLeetcodeNo(Integer leetcodeNo) {
        this.leetcodeNo = leetcodeNo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPatternGroup() {
        return patternGroup;
    }

    public void setPatternGroup(String patternGroup) {
        this.patternGroup = patternGroup;
    }

    public String getLectureRef() {
        return lectureRef;
    }

    public void setLectureRef(String lectureRef) {
        this.lectureRef = lectureRef;
    }

    public String getWeekendTarget() {
        return weekendTarget;
    }

    public void setWeekendTarget(String weekendTarget) {
        this.weekendTarget = weekendTarget;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getCallout() {
        return callout;
    }

    public void setCallout(String callout) {
        this.callout = callout;
    }

    public String getDriveFolderUrl() {
        return driveFolderUrl;
    }

    public void setDriveFolderUrl(String driveFolderUrl) {
        this.driveFolderUrl = driveFolderUrl;
    }

    public LocalDate getSolvedAt() {
        return solvedAt;
    }

    public void setSolvedAt(LocalDate solvedAt) {
        this.solvedAt = solvedAt;
    }

    public LocalDate getDay2Due() {
        return day2Due;
    }

    public void setDay2Due(LocalDate day2Due) {
        this.day2Due = day2Due;
    }

    public boolean isDay2Done() {
        return day2Done;
    }

    public void setDay2Done(boolean day2Done) {
        this.day2Done = day2Done;
    }

    public LocalDate getDay14Due() {
        return day14Due;
    }

    public void setDay14Due(LocalDate day14Due) {
        this.day14Due = day14Due;
    }

    public boolean isDay14Done() {
        return day14Done;
    }

    public void setDay14Done(boolean day14Done) {
        this.day14Done = day14Done;
    }

    public String getNoteChoice() {
        return noteChoice;
    }

    public void setNoteChoice(String noteChoice) {
        this.noteChoice = noteChoice;
    }

    public String getNoteChanges() {
        return noteChanges;
    }

    public void setNoteChanges(String noteChanges) {
        this.noteChanges = noteChanges;
    }

    public String getNoteStop() {
        return noteStop;
    }

    public void setNoteStop(String noteStop) {
        this.noteStop = noteStop;
    }

    public String getNoteGotcha() {
        return noteGotcha;
    }

    public void setNoteGotcha(String noteGotcha) {
        this.noteGotcha = noteGotcha;
    }
}
