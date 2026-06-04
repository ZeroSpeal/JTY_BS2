package com.jty.bs.module.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jty.bs.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Knowledge document entity — maps to "knowledge_doc" table.
 * Stores uploaded document metadata and parsed text content.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_doc")
public class KnowledgeDoc extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Uploader user id */
    private Long userId;

    /** Document title (file name by default) */
    private String title;

    /** Parsed text content (stored as LONGTEXT, max ~100KB) */
    private String content;

    /** File extension: pdf / txt / doc / docx */
    private String fileType;

    /** Original file name */
    private String fileName;

    /** File size in bytes */
    private Long fileSize;
}
