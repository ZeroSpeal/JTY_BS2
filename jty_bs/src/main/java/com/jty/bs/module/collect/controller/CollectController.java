package com.jty.bs.module.collect.controller;

import com.jty.bs.common.PageResult;
import com.jty.bs.common.Result;
import com.jty.bs.module.collect.dto.CollectDTO;
import com.jty.bs.module.collect.service.CollectService;
import com.jty.bs.security.LoginUser;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * Collect/Bookmark Controller — all endpoints require JWT.
 */
@RestController
@RequestMapping("/api/collect")
public class CollectController {

    @Resource
    private CollectService collectService;

    /** Bookmark a chat record */
    @PostMapping("/{recordId}")
    public Result<CollectDTO> add(@PathVariable Long recordId) {
        Long userId = LoginUser.get().getUserId();
        CollectDTO dto = collectService.add(recordId, userId);
        return Result.success("收藏成功", dto);
    }

    /** Remove a bookmark */
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        Long userId = LoginUser.get().getUserId();
        collectService.remove(id, userId);
        return Result.ok("已取消收藏");
    }

    /** List bookmarks (paginated) */
    @GetMapping("/list")
    public Result<PageResult<CollectDTO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = LoginUser.get().getUserId();
        PageResult<CollectDTO> result = collectService.list(page, size, userId);
        return Result.success(result);
    }
}
