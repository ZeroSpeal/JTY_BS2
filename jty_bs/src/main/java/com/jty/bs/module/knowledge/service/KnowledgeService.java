package com.jty.bs.module.knowledge.service;

import com.jty.bs.common.PageResult;
import com.jty.bs.module.knowledge.dto.KnowledgeDocDTO;
import org.springframework.web.multipart.MultipartFile;

/**
 * Knowledge base business logic interface.
 */
public interface KnowledgeService {

    /** Upload and parse a file, store its content */
    KnowledgeDocDTO upload(MultipartFile file, Long userId);

    /** List user's documents with pagination */
    PageResult<KnowledgeDocDTO> list(Integer page, Integer size, Long userId);

    /** Get document detail including content */
    KnowledgeDocDTO getDetail(Long id, Long userId);

    /** Delete a document */
    void delete(Long id, Long userId);

    /** Search relevant knowledge content for RAG */
    String searchRelevant(Long userId, String question);
}
