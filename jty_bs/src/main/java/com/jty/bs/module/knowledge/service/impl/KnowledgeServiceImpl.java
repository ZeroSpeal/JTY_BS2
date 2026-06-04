package com.jty.bs.module.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jty.bs.common.BusinessException;
import com.jty.bs.common.PageResult;
import com.jty.bs.common.ResultCode;
import com.jty.bs.module.chat.service.impl.ChatServiceImpl;
import com.jty.bs.module.knowledge.dto.KnowledgeDocDTO;
import com.jty.bs.module.knowledge.entity.KnowledgeDoc;
import com.jty.bs.module.knowledge.mapper.KnowledgeDocMapper;
import com.jty.bs.module.knowledge.service.KnowledgeService;
import com.jty.bs.utils.FileParserUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Knowledge service implementation — file upload, parsing, and RAG search.
 * Also implements KnowledgeContextProvider to plug into ChatServiceImpl.
 */
@Slf4j
@Service("knowledgeServiceProxy")
public class KnowledgeServiceImpl implements KnowledgeService, ChatServiceImpl.KnowledgeContextProvider {

    @Resource
    private KnowledgeDocMapper knowledgeDocMapper;

    @Override
    @Transactional
    public KnowledgeDocDTO upload(MultipartFile file, Long userId) {
        // Validate file
        String originalName = file.getOriginalFilename();
        String fileType = FileParserUtil.getFileExtension(originalName);

        if (!FileParserUtil.isAllowedType(fileType)) {
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "不支持的文件格式，仅支持: PDF, TXT, DOC, DOCX");
        }

        // Parse file content
        String content = FileParserUtil.parse(file, fileType);
        if (!StringUtils.hasText(content)) {
            throw new BusinessException(ResultCode.FILE_PARSE_ERROR, "文件内容为空或无法解析");
        }

        // Build entity
        KnowledgeDoc doc = new KnowledgeDoc();
        doc.setUserId(userId);
        doc.setTitle(originalName);
        doc.setContent(content);
        doc.setFileType(fileType);
        doc.setFileName(originalName);
        doc.setFileSize(file.getSize());

        knowledgeDocMapper.insert(doc);
        log.info("Document uploaded: id={}, fileName={}, size={}", doc.getId(), originalName, content.length());

        return toDTO(doc, false);
    }

    @Override
    public PageResult<KnowledgeDocDTO> list(Integer page, Integer size, Long userId) {
        LambdaQueryWrapper<KnowledgeDoc> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeDoc::getUserId, userId)
               .orderByDesc(KnowledgeDoc::getCreateTime);

        Page<KnowledgeDoc> pageResult = knowledgeDocMapper.selectPage(new Page<>(page, size), wrapper);

        List<KnowledgeDocDTO> records = pageResult.getRecords().stream()
                .map(doc -> toDTO(doc, false))
                .collect(Collectors.toList());

        return PageResult.of(pageResult.getTotal(), records);
    }

    @Override
    public KnowledgeDocDTO getDetail(Long id, Long userId) {
        KnowledgeDoc doc = knowledgeDocMapper.selectById(id);
        if (doc == null || !doc.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文档不存在");
        }
        return toDTO(doc, true);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        KnowledgeDoc doc = knowledgeDocMapper.selectById(id);
        if (doc == null || !doc.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文档不存在");
        }
        knowledgeDocMapper.deleteById(id);
        log.info("Document deleted: id={}", id);
    }

    /**
     * RAG search: split question into keywords, match against user's documents
     * using SQL LIKE, and concatenate top 3 results as context.
     *
     * This is a simple keyword-based approach. For production, replace with
     * vector search (Elasticsearch / Milvus / Redis vector search) for
     * semantic matching.
     */
    @Override
    public String searchRelevant(Long userId, String question) {
        if (!StringUtils.hasText(question)) return null;

        // Split question into keywords (Chinese: character-level; English: word-level)
        String[] keywords = question.split("[\\s，,。.！!？?]+");
        if (keywords.length == 0) return null;

        // Build LIKE conditions OR'd together
        LambdaQueryWrapper<KnowledgeDoc> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeDoc::getUserId, userId);
        // Search using the first meaningful keyword
        for (String kw : keywords) {
            if (kw.length() >= 2) {
                wrapper.like(KnowledgeDoc::getContent, kw);
                break;
            }
        }
        wrapper.last("LIMIT 3");

        List<KnowledgeDoc> docs = knowledgeDocMapper.selectList(wrapper);
        if (docs.isEmpty()) return null;

        // Concatenate top results as context (truncated per doc)
        StringBuilder context = new StringBuilder();
        for (KnowledgeDoc doc : docs) {
            String snippet = doc.getContent();
            if (snippet != null && snippet.length() > 2000) {
                snippet = snippet.substring(0, 2000) + "...";
            }
            context.append("【").append(doc.getTitle()).append("】\n")
                   .append(snippet).append("\n\n");
        }

        log.info("RAG search: question='{}', matched {} docs", question, docs.size());
        return context.toString();
    }

    // ---- DTO Converter ----

    private KnowledgeDocDTO toDTO(KnowledgeDoc doc, boolean includeContent) {
        KnowledgeDocDTO dto = new KnowledgeDocDTO();
        dto.setId(doc.getId());
        dto.setTitle(doc.getTitle());
        dto.setFileType(doc.getFileType());
        dto.setFileName(doc.getFileName());
        dto.setFileSize(doc.getFileSize());
        if (doc.getCreateTime() != null) {
            dto.setCreateTime(doc.getCreateTime().toString());
        }
        if (includeContent) {
            dto.setContent(doc.getContent());
        }
        return dto;
    }
}
