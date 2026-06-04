package com.jty.bs.module.chat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Ask question request DTO.
 */
@Data
public class ChatAskDTO {

    /** Session id — if null or 0, a new session is auto-created */
    private Long sessionId;

    /** User's question */
    @NotBlank(message = "问题内容不能为空")
    private String question;

    /** Whether to search knowledge base for context */
    private Boolean useKnowledge = false;

    /** AI role type: default / programming / study */
    private String roleType = "default";
}
