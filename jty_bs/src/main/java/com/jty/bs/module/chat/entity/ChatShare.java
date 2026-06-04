package com.jty.bs.module.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jty.bs.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Chat share entity — maps to "chat_share" table.
 * Stores share tokens for read-only conversation access.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_share")
public class ChatShare extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** The session being shared */
    private Long sessionId;

    /** Who created the share */
    private Long userId;

    /** Unique share token (UUID) */
    private String token;

    /** Optional expiration time */
    private LocalDateTime expireTime;
}
