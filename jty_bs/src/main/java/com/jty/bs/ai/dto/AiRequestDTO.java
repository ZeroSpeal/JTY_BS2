package com.jty.bs.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * DeepSeek Chat Completion request body.
 * Matches the OpenAI-compatible API schema.
 */
@Data
public class AiRequestDTO {

    /** Model name (e.g. "deepseek-chat") */
    private String model;

    /** Conversation messages */
    private List<AiMessage> messages;

    /** Sampling temperature (0.0 - 2.0) */
    private Double temperature;

    /** Maximum tokens in the response */
    @JsonProperty("max_tokens")
    private Integer maxTokens;

    /** Whether to stream the response */
    private Boolean stream = false;
}
