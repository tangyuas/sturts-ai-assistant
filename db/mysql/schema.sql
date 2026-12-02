-- =====================================================================
-- 知序 · AI 学习工作室 —— MySQL 8 建表脚本
--
--   应用启动时会自动执行（app.properties 中 db.init=true）。
--   手工执行：
--     mysql -u learning -p learning_assistant < db/mysql/schema.sql
--
-- 时间字段统一存 BIGINT（epoch milliseconds），避免 JDBC 时区差异。
-- =====================================================================

CREATE TABLE IF NOT EXISTS chat_session (
    id          VARCHAR(36)  NOT NULL,
    title       VARCHAR(160) NOT NULL,
    mode        VARCHAR(24)  NOT NULL,
    created_at  BIGINT       NOT NULL,
    updated_at  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    KEY idx_session_updated (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS chat_message (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    session_id  VARCHAR(36)  NOT NULL,
    role        VARCHAR(16)  NOT NULL,
    content     TEXT         NOT NULL,
    created_at  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    KEY idx_message_session (session_id, id),
    CONSTRAINT fk_message_session
        FOREIGN KEY (session_id) REFERENCES chat_session (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS study_plan (
    id            VARCHAR(36)  NOT NULL,
    goal          VARCHAR(160) NOT NULL,
    level         VARCHAR(24)  NOT NULL,
    weekly_hours  INT          NOT NULL,
    weeks         INT          NOT NULL,
    plan_json     TEXT         NOT NULL,
    created_at    BIGINT       NOT NULL,
    PRIMARY KEY (id),
    KEY idx_plan_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS quiz_set (
    id              VARCHAR(36)  NOT NULL,
    topic           VARCHAR(120) NOT NULL,
    difficulty      VARCHAR(24)  NOT NULL,
    questions_json  TEXT         NOT NULL,
    created_at      BIGINT       NOT NULL,
    PRIMARY KEY (id),
    KEY idx_quiz_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS quiz_attempt (
    id          VARCHAR(36)  NOT NULL,
    topic       VARCHAR(120) NOT NULL,
    difficulty  VARCHAR(24)  NOT NULL,
    total       INT          NOT NULL,
    correct     INT          NOT NULL,
    score       INT          NOT NULL,
    created_at  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    KEY idx_attempt_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS topic_progress (
    topic         VARCHAR(120) NOT NULL,
    mastery       INT          NOT NULL,
    interactions  INT          NOT NULL,
    updated_at    BIGINT       NOT NULL,
    PRIMARY KEY (topic)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS learning_event (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    kind        VARCHAR(24)  NOT NULL,
    topic       VARCHAR(160) NULL,
    minutes     INT          NOT NULL,
    created_at  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    KEY idx_event_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
