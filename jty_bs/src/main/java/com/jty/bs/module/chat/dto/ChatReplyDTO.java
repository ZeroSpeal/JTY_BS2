package com.jty.bs.module.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI reply response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatReplyDTO {

    /** Record id of the saved Q&A */
    private Long recordId;

    /** AI's answer text */
    private String answer;

    /** Session title (may be updated if this was the first question) */
    private String sessionTitle;
}
