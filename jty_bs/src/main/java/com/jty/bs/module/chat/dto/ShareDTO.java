package com.jty.bs.module.chat.dto;

import lombok.Data;

/**
 * Response DTO for conversation sharing.
 */
@Data
public class ShareDTO {
    /** Share token (URL-safe UUID) */
    private String token;

    /** Full share URL that can be opened in browser */
    private String shareUrl;
}
