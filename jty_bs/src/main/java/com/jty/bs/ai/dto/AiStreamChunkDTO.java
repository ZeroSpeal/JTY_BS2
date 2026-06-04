package com.jty.bs.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * SSE stream chunk from OpenAI-compatible API.
 * Each chunk contains a delta (partial content) in choices[0].delta.content.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiStreamChunkDTO {

    private String id;
    private String object;
    private Long created;
    private String model;
    private List<Choice> choices;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Choice {
        private Integer index;
        private Delta delta;

        @JsonProperty("finish_reason")
        private String finishReason;
    }

    @Data
    public static class Delta {
        private String role;
        private String content;
    }

    /** Extract the delta content from this chunk, or null if none */
    public String getDeltaContent() {
        if (choices != null && !choices.isEmpty()
                && choices.get(0).getDelta() != null) {
            return choices.get(0).getDelta().getContent();
        }
        return null;
    }
}
