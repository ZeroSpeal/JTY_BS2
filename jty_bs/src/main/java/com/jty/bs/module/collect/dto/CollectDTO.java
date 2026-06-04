package com.jty.bs.module.collect.dto;

import lombok.Data;

/**
 * Bookmark response DTO — includes bookmark id + chat record snippet.
 */
@Data
public class CollectDTO {

    private Long id;
    private Long recordId;
    private String question;
    private String answer;
    private String createTime;
}
