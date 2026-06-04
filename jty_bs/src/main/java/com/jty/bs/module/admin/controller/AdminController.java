package com.jty.bs.module.admin.controller;

import com.jty.bs.common.PageResult;
import com.jty.bs.common.Result;
import com.jty.bs.common.SystemConstant;
import com.jty.bs.exception.types.UnauthorizedException;
import com.jty.bs.module.admin.dto.BatchDeleteDTO;
import com.jty.bs.module.admin.dto.StatsDTO;
import com.jty.bs.module.admin.service.AdminService;
import com.jty.bs.module.chat.entity.ChatRecord;
import com.jty.bs.module.knowledge.entity.KnowledgeDoc;
import com.jty.bs.module.user.entity.User;
import com.jty.bs.security.LoginUser;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * Admin Controller — all endpoints require ADMIN role.
 * Role check is performed at the controller level as a second
 * layer of defense (JWT interceptor already verified the token).
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Resource
    private AdminService adminService;

    /** Ensure the current user is an admin; throws 403 otherwise */
    private void requireAdmin() {
        LoginUser.UserInfo user = LoginUser.get();
        if (user == null || !SystemConstant.ROLE_ADMIN.equals(user.getRole())) {
            throw new UnauthorizedException("权限不足，需要管理员权限");
        }
    }

    // ---- Statistics ----

    @GetMapping("/stats/users")
    public Result<List<StatsDTO>> userStats(@RequestParam(defaultValue = "30") int days) {
        requireAdmin();
        return Result.success(adminService.userRegistrationStats(days));
    }

    @GetMapping("/stats/chats")
    public Result<List<StatsDTO>> chatStats(@RequestParam(defaultValue = "30") int days) {
        requireAdmin();
        return Result.success(adminService.chatRecordStats(days));
    }

    // ---- User Management ----

    @GetMapping("/users")
    public Result<PageResult<User>> listUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword) {
        requireAdmin();
        return Result.success(adminService.listUsers(page, size, keyword));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        requireAdmin();
        adminService.updateUserStatus(id, body.get("status"));
        return Result.ok("用户状态已更新");
    }

    // ---- Chat Record Management ----

    @GetMapping("/chat-records")
    public Result<PageResult<ChatRecord>> listChatRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword) {
        requireAdmin();
        return Result.success(adminService.listChatRecords(page, size, userId, keyword));
    }

    // ---- Knowledge Doc Management ----

    @GetMapping("/knowledge-docs")
    public Result<PageResult<KnowledgeDoc>> listKnowledgeDocs(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword) {
        requireAdmin();
        return Result.success(adminService.listKnowledgeDocs(page, size, userId, keyword));
    }

    // ---- Batch Delete ----

    @PostMapping("/batch-delete")
    public Result<Void> batchDelete(@Valid @RequestBody BatchDeleteDTO dto) {
        requireAdmin();
        adminService.batchDelete(dto.getType(), dto.getIds());
        return Result.ok("批量删除成功");
    }
}
