-- ============================================================
-- H2 内嵌数据库建表脚本（应用启动时自动执行）
-- ============================================================

-- 1. 用户表
CREATE TABLE IF NOT EXISTS user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL,
    password    VARCHAR(255) NOT NULL,
    nickname    VARCHAR(100),
    email       VARCHAR(100),
    phone       VARCHAR(20),
    avatar      VARCHAR(500),
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER',
    status      INT          NOT NULL DEFAULT 1,
    deleted     INT          NOT NULL DEFAULT 0,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_username ON user (username);

-- 2. 会话表
CREATE TABLE IF NOT EXISTS chat_session (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    title       VARCHAR(200) NOT NULL DEFAULT 'New Chat',
    deleted     INT          NOT NULL DEFAULT 0,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_session_user ON chat_session (user_id);

-- 3. 聊天记录表
CREATE TABLE IF NOT EXISTS chat_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id  BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    question    VARCHAR(10000) NOT NULL,
    answer      VARCHAR(10000) NOT NULL,
    deleted     INT          NOT NULL DEFAULT 0,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_record_session ON chat_record (session_id);
CREATE INDEX IF NOT EXISTS idx_record_user ON chat_record (user_id);

-- 4. 知识库文档表
CREATE TABLE IF NOT EXISTS knowledge_doc (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    title       VARCHAR(200) NOT NULL,
    content     CLOB,
    file_type   VARCHAR(20),
    file_name   VARCHAR(200),
    file_size   BIGINT,
    deleted     INT          NOT NULL DEFAULT 0,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_doc_user ON knowledge_doc (user_id);

-- 5. 收藏表
CREATE TABLE IF NOT EXISTS collect (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    record_id   BIGINT       NOT NULL,
    deleted     INT          NOT NULL DEFAULT 0,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_collect_user ON collect (user_id);
CREATE INDEX IF NOT EXISTS idx_collect_record ON collect (record_id);

-- 6. 系统配置表（Key-Value存储，用于API设置等运行时可改配置）
CREATE TABLE IF NOT EXISTS system_config (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key  VARCHAR(100)  NOT NULL,
    config_value VARCHAR(500) NOT NULL,
    deleted     INT          NOT NULL DEFAULT 0,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_config_key ON system_config (config_key);

-- 7. 对话分享表
CREATE TABLE IF NOT EXISTS chat_share (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id  BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    token       VARCHAR(64)  NOT NULL,
    expire_time TIMESTAMP,
    deleted     INT          NOT NULL DEFAULT 0,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_share_token ON chat_share (token);
CREATE INDEX IF NOT EXISTS idx_share_session ON chat_share (session_id);

-- ============================================================
-- 默认账号（仅在表为空时插入，首次启动后生效）
-- 管理员: admin / admin123
-- 普通用户: test / test123
-- 首次登录后请修改密码！
-- ============================================================
INSERT INTO user (username, password, nickname, role, status)
SELECT 'admin', '$2a$10$sT6cc/nXGwEkRs0eBcnuKObUtaq.GQ89jcMq9iteK2fSP/nztp5oC', 'System Admin', 'ADMIN', 1
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'admin');

INSERT INTO user (username, password, nickname, role, status)
SELECT 'test', '$2a$10$FHwLJM4jq0j17T5b5ufyL.C2A2cwsDfopfqicbs7XgvOXe7eYeIAq', 'Test User', 'USER', 1
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'test');
