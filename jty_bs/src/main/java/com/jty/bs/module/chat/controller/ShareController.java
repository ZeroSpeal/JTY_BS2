package com.jty.bs.module.chat.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jty.bs.common.Result;
import com.jty.bs.module.chat.dto.ChatRecordDTO;
import com.jty.bs.module.chat.entity.ChatRecord;
import com.jty.bs.module.chat.entity.ChatSession;
import com.jty.bs.module.chat.entity.ChatShare;
import com.jty.bs.module.chat.mapper.ChatRecordMapper;
import com.jty.bs.module.chat.mapper.ChatSessionMapper;
import com.jty.bs.module.chat.mapper.ChatShareMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Public share controller — NO authentication required.
 * Allows anyone with a valid share token to view a conversation.
 */
@Slf4j
@RestController
@RequestMapping("/api/share")
public class ShareController {

    @Resource
    private ChatShareMapper shareMapper;

    @Resource
    private ChatSessionMapper sessionMapper;

    @Resource
    private ChatRecordMapper recordMapper;

    /** View a shared conversation by token */
    @GetMapping("/{token}")
    public Result<Map<String, Object>> view(@PathVariable String token) {
        // Look up share token
        LambdaQueryWrapper<ChatShare> shareWrapper = new LambdaQueryWrapper<>();
        shareWrapper.eq(ChatShare::getToken, token);
        ChatShare share = shareMapper.selectOne(shareWrapper);

        if (share == null) {
            return Result.error(404, "分享链接不存在或已失效");
        }

        // Check expiration
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            return Result.error(410, "分享链接已过期");
        }

        // Load session
        ChatSession session = sessionMapper.selectById(share.getSessionId());
        if (session == null) {
            return Result.error(404, "原会话已被删除");
        }

        // Load records
        LambdaQueryWrapper<ChatRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(ChatRecord::getSessionId, share.getSessionId())
                     .orderByAsc(ChatRecord::getCreateTime);
        List<ChatRecord> records = recordMapper.selectList(recordWrapper);

        List<ChatRecordDTO> recordDTOs = records.stream().map(r -> {
            ChatRecordDTO dto = new ChatRecordDTO();
            dto.setId(r.getId());
            dto.setSessionId(r.getSessionId());
            dto.setQuestion(r.getQuestion());
            dto.setAnswer(r.getAnswer());
            dto.setCreateTime(r.getCreateTime() != null ? r.getCreateTime().toString() : null);
            return dto;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("title", session.getTitle());
        result.put("records", recordDTOs);
        return Result.success(result);
    }
}
