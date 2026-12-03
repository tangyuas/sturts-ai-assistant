-- =====================================================================
-- 测试专用：H2 2.x（MODE=MySQL）建表脚本
-- 生产环境使用 db/mysql/schema.sql，本文件只服务于单元/集成测试。
-- =====================================================================

CREATE TABLE IF NOT EXISTS chat_session (
    id          VARCHAR(36)  PRIMARY KEY,
    title       VARCHAR(160) NOT NULL,
    mode        VARCHAR(24)  NOT NULL,
    created_at  BIGINT       NOT NULL,
    updated_at  BIGINT       NOT NULL
);

CREATE TABLE IF NOT EXISTS chat_message (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    session_id  VARCHAR(36)  NOT NULL,
    role        VARCHAR(16)  NOT NULL,
    content     CLOB         NOT NULL,
    created_at  BIGINT       NOT NULL,
    CONSTRAINT fk_message_session FOREIGN KEY (session_id)
        REFERENCES chat_session (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_message_session ON chat_message (session_id, id);

CREATE TABLE IF NOT EXISTS study_plan (
    id            VARCHAR(36)  PRIMARY KEY,
    goal          VARCHAR(160) NOT NULL,
    level         VARCHAR(24)  NOT NULL,
    weekly_hours  INT          NOT NULL,
    weeks         INT          NOT NULL,
    plan_json     CLOB         NOT NULL,
    created_at    BIGINT       NOT NULL
);

CREATE TABLE IF NOT EXISTS quiz_set (
    id              VARCHAR(36)  PRIMARY KEY,
    topic           VARCHAR(120) NOT NULL,
    difficulty      VARCHAR(24)  NOT NULL,
    questions_json  CLOB         NOT NULL,
    created_at      BIGINT       NOT NULL
);

CREATE TABLE IF NOT EXISTS quiz_attempt (
    id          VARCHAR(36)  PRIMARY KEY,
    topic       VARCHAR(120) NOT NULL,
    difficulty  VARCHAR(24)  NOT NULL,
    total       INT          NOT NULL,
    correct     INT          NOT NULL,
    score       INT          NOT NULL,
    created_at  BIGINT       NOT NULL
);

CREATE TABLE IF NOT EXISTS topic_progress (
    topic         VARCHAR(120) PRIMARY KEY,
    mastery       INT          NOT NULL,
    interactions  INT          NOT NULL,
    updated_at    BIGINT       NOT NULL
);

CREATE TABLE IF NOT EXISTS learning_event (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    kind        VARCHAR(24)  NOT NULL,
    topic       VARCHAR(160),
    minutes     INT          NOT NULL,
    created_at  BIGINT       NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_event_created ON learning_event (created_at);
