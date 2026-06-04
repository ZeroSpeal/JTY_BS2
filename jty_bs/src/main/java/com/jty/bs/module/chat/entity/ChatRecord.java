package com.jty.bs.module.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jty.bs.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Chat record entity — maps to "chat_record" table.
 * Each record stores one Q&A pair: the user's question and the AI's answer.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_record")
public class ChatRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Belonging session id */
    private Long sessionId;

    /** Owner user id (denormalized for efficient querying) */
    private Long userId;

    /** User's question content */
    private String question;

    /** AI's answer content */
    private String answer;
}
