package com.jty.bs.module.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jty.bs.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Chat session entity — maps to "chat_session" table.
 * A user can have multiple sessions, each containing multiple chat records.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_session")
public class ChatSession extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Owner user id */
    private Long userId;

    /** Session title (auto-generated from first question) */
    private String title;
}
