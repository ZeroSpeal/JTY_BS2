package com.jty.bs.module.knowledge.dto;

import lombok.Data;

/**
 * Knowledge document response DTO (content excluded for list views).
 */
@Data
public class KnowledgeDocDTO {

    private Long id;
    private String title;
    private String content;
    private String fileType;
    private String fileName;
    private Long fileSize;
    private String createTime;
}
