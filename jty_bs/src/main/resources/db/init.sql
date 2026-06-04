-- ============================================================
-- Intelligent Knowledge Base Q&A System — Database Init Script
-- Target: MySQL 8.0+
-- Run: mysql -u root -p < init.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS jty_bs
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE jty_bs;

-- ============================================================
-- 1. User Table
-- ============================================================
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `username`    VARCHAR(50)  NOT NULL COMMENT 'Login username',
    `password`    VARCHAR(255) NOT NULL COMMENT 'BCrypt encrypted password',
    `nickname`    VARCHAR(100) DEFAULT NULL COMMENT 'Display name',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT 'Email address',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT 'Phone number',
    `avatar`      VARCHAR(500) DEFAULT NULL COMMENT 'Avatar image URL',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'Role: ADMIN / USER',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT 'Status: 0=disabled, 1=active',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT 'Logical delete: 0=normal, 1=deleted',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update time',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_username` (`username`),
    INDEX `idx_user_status` (`status`),
    INDEX `idx_user_role` (`role`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='User table';

-- ============================================================
-- 2. Chat Session Table
-- ============================================================
CREATE TABLE IF NOT EXISTS `chat_session` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `user_id`     BIGINT       NOT NULL COMMENT 'Owner user id',
    `title`       VARCHAR(200) NOT NULL DEFAULT 'New Chat' COMMENT 'Session title',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT 'Logical delete',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update time',
    PRIMARY KEY (`id`),
    INDEX `idx_session_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='Chat session table';

-- ============================================================
-- 3. Chat Record Table
-- ============================================================
CREATE TABLE IF NOT EXISTS `chat_record` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `session_id`  BIGINT       NOT NULL COMMENT 'Belonging session id',
    `user_id`     BIGINT       NOT NULL COMMENT 'Owner user id',
    `question`    TEXT         NOT NULL COMMENT 'User question content',
    `answer`      TEXT         NOT NULL COMMENT 'AI answer content',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT 'Logical delete',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (`id`),
    INDEX `idx_record_session` (`session_id`),
    INDEX `idx_record_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='Chat record table';

-- ============================================================
-- 4. Knowledge Document Table
-- ============================================================
CREATE TABLE IF NOT EXISTS `knowledge_doc` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `user_id`     BIGINT       NOT NULL COMMENT 'Uploader user id',
    `title`       VARCHAR(200) NOT NULL COMMENT 'Document title',
    `content`     LONGTEXT     DEFAULT NULL COMMENT 'Parsed text content (max ~100KB stored)',
    `file_type`   VARCHAR(20)  DEFAULT NULL COMMENT 'File type: pdf/txt/doc/docx',
    `file_name`   VARCHAR(200) DEFAULT NULL COMMENT 'Original file name',
    `file_size`   BIGINT       DEFAULT NULL COMMENT 'File size in bytes',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT 'Logical delete',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (`id`),
    INDEX `idx_doc_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='Knowledge document table';

-- ============================================================
-- 5. Bookmark / Collect Table
-- ============================================================
CREATE TABLE IF NOT EXISTS `collect` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `user_id`     BIGINT       NOT NULL COMMENT 'User who bookmarked',
    `record_id`   BIGINT       NOT NULL COMMENT 'Bookmarked chat record id',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT 'Logical delete',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (`id`),
    INDEX `idx_collect_user` (`user_id`),
    INDEX `idx_collect_record` (`record_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='Bookmark/Collect table';

-- ============================================================
-- Default admin user (password: admin123 — BCrypt hashed)
-- IMPORTANT: Change the password after first login!
-- ============================================================
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`)
VALUES ('admin',
        '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh',
        'System Admin',
        'ADMIN',
        1)
ON DUPLICATE KEY UPDATE `username` = `username`;
-- Note: The above hash is a placeholder. On first run, register the admin user
-- through the application at /api/user/register, then manually update the role to 'ADMIN',
-- OR generate a proper BCrypt hash for your desired admin password.
