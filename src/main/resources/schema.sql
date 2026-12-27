-- DSA Reverse Tracker Schema (Steps 1-6 only; Step 0 excluded)
-- Target: TiDB Cloud (MySQL-compatible, port 4000 with TLS)

CREATE TABLE IF NOT EXISTS roadmap_steps (
    step_number INT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    track VARCHAR(30) NOT NULL,
    question_count INT NOT NULL,
    description VARCHAR(500),
    CONSTRAINT chk_step_no_zero CHECK (step_number BETWEEN 1 AND 6)
);

CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    leetcode_number INT NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    step_number INT NOT NULL,
    track VARCHAR(30) NOT NULL,
    topic_or_family VARCHAR(120) NOT NULL,
    pattern VARCHAR(120) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    weekend_target VARCHAR(40),
    lecture_range VARCHAR(60),
    is_diagnostic BOOLEAN NOT NULL DEFAULT FALSE,
    day0_date DATE,
    plus_2d_date DATE,
    plus_2d_done BOOLEAN NOT NULL DEFAULT FALSE,
    plus_2w_date DATE,
    plus_2w_done BOOLEAN NOT NULL DEFAULT FALSE,
    note_choice VARCHAR(500),
    note_changes VARCHAR(500),
    note_stops VARCHAR(500),
    note_gotcha VARCHAR(1000),
    CONSTRAINT chk_q_step_range CHECK (step_number BETWEEN 1 AND 6),
    CONSTRAINT fk_q_step FOREIGN KEY (step_number) REFERENCES roadmap_steps(step_number)
);

CREATE TABLE IF NOT EXISTS question_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    language VARCHAR(10) NOT NULL, -- JAVA or CPP
    stage VARCHAR(10) NOT NULL,    -- DAY_0, DAY_2, DAY_14
    file_path VARCHAR(300) NOT NULL,
    passed BOOLEAN NOT NULL DEFAULT TRUE,
    gotcha VARCHAR(1000),
    attempted_at DATETIME NOT NULL,
    CONSTRAINT fk_attempt_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS playlists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    instructor VARCHAR(100) NOT NULL,
    step_number INT NOT NULL,
    track VARCHAR(30) NOT NULL,
    total_videos INT NOT NULL,
    active_videos INT NOT NULL,
    duration_label VARCHAR(40) NOT NULL,
    setup_tag VARCHAR(120),
    setup_language VARCHAR(30),
    CONSTRAINT chk_pl_step_range CHECK (step_number BETWEEN 1 AND 6)
);

CREATE TABLE IF NOT EXISTS playlist_lectures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    playlist_id BIGINT NOT NULL,
    lecture_number INT NOT NULL,
    title VARCHAR(220) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, SKIP_PRIVATE, DEFER_AFTER_STEP2
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_lecture_playlist FOREIGN KEY (playlist_id) REFERENCES playlists(id) ON DELETE CASCADE
);
