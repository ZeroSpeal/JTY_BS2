package com.jty.bs.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A single message in a chat completion conversation.
 * Follows the OpenAI/DeepSeek message format.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiMessage {

    /** Role: "system", "user", or "assistant" */
    private String role;

    /** Message content */
    private String content;
}
