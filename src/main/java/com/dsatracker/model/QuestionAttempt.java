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
@Table(name = "question_attempts")
public class QuestionAttempt {

    public enum Language {
        JAVA("java", "java"),
        CPP("cpp", "cpp");

        private final String folder;
        private final String extension;

        Language(String folder, String extension) {
            this.folder = folder;
            this.extension = extension;
        }

        public String getFolder() {
            return folder;
        }

        public String getExtension() {
            return extension;
        }
    }

    public enum Stage {
        DAY0(0, "Day0"),
        DAY2(2, "Day2"),
        DAY14(14, "Day14");

        private final int dayOffset;
        private final String filePrefix;

        Stage(int dayOffset, String filePrefix) {
            this.dayOffset = dayOffset;
            this.filePrefix = filePrefix;
        }

        public int getDayOffset() {
            return dayOffset;
        }

        public String getFilePrefix() {
            return filePrefix;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "question_id", nullable = false)
    private Integer questionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "enum('DAY0','DAY2','DAY14')")
    private Stage stage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "enum('JAVA','CPP')")
    private Language language;

    @Column(name = "file_name", nullable = false, length = 40)
    private String fileName;

    @Column(name = "completed_at", nullable = false)
    private Instant completedAt;

    public QuestionAttempt() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Integer questionId) {
        this.questionId = questionId;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
