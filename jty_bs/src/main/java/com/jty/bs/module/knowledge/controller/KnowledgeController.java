package com.jty.bs.module.knowledge.controller;

import com.jty.bs.common.PageResult;
import com.jty.bs.common.Result;
import com.jty.bs.module.knowledge.dto.KnowledgeDocDTO;
import com.jty.bs.module.knowledge.service.KnowledgeService;
import com.jty.bs.security.LoginUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * Knowledge Base Controller — all endpoints require JWT.
 * Handles file upload, document listing, detail, and deletion.
 */
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    @Resource
    private KnowledgeService knowledgeService;

    /** Upload a document (PDF/TXT/DOC/DOCX) */
    @PostMapping("/upload")
    public Result<KnowledgeDocDTO> upload(@RequestParam("file") MultipartFile file) {
        Long userId = LoginUser.get().getUserId();
        KnowledgeDocDTO doc = knowledgeService.upload(file, userId);
        return Result.success("文档上传成功", doc);
    }

    /** List user's documents (paginated) */
    @GetMapping("/list")
    public Result<PageResult<KnowledgeDocDTO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = LoginUser.get().getUserId();
        PageResult<KnowledgeDocDTO> result = knowledgeService.list(page, size, userId);
        return Result.success(result);
    }

    /** Get document detail (includes content) */
    @GetMapping("/{id}")
    public Result<KnowledgeDocDTO> getDetail(@PathVariable Long id) {
        Long userId = LoginUser.get().getUserId();
        KnowledgeDocDTO doc = knowledgeService.getDetail(id, userId);
        return Result.success(doc);
    }

    /** Delete a document */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = LoginUser.get().getUserId();
        knowledgeService.delete(id, userId);
        return Result.ok("文档已删除");
    }
}
