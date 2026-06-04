package com.jty.bs.module.chat.dto;

import lombok.Data;

/**
 * Chat record (Q&A pair) response DTO.
 */
@Data
public class ChatRecordDTO {

    private Long id;
    private Long sessionId;
    private String question;
    private String answer;
    private String createTime;
}
