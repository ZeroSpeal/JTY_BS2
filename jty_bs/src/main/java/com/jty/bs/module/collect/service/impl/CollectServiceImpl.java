package com.jty.bs.module.collect.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jty.bs.common.BusinessException;
import com.jty.bs.common.PageResult;
import com.jty.bs.common.ResultCode;
import com.jty.bs.module.chat.entity.ChatRecord;
import com.jty.bs.module.chat.mapper.ChatRecordMapper;
import com.jty.bs.module.collect.dto.CollectDTO;
import com.jty.bs.module.collect.entity.Collect;
import com.jty.bs.module.collect.mapper.CollectMapper;
import com.jty.bs.module.collect.service.CollectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Collect service implementation.
 */
@Slf4j
@Service
public class CollectServiceImpl implements CollectService {

    @Resource
    private CollectMapper collectMapper;

    @Resource
    private ChatRecordMapper chatRecordMapper;

    @Override
    @Transactional
    public CollectDTO add(Long recordId, Long userId) {
        // Verify record exists
        ChatRecord record = chatRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "聊天记录不存在");
        }

        // Check duplicate
        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, userId)
               .eq(Collect::getRecordId, recordId);
        if (collectMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "已收藏过该回复");
        }

        Collect collect = new Collect();
        collect.setUserId(userId);
        collect.setRecordId(recordId);
        collectMapper.insert(collect);

        log.info("Bookmark added: userId={}, recordId={}", userId, recordId);

        CollectDTO dto = new CollectDTO();
        dto.setId(collect.getId());
        dto.setRecordId(recordId);
        dto.setQuestion(record.getQuestion());
        dto.setAnswer(record.getAnswer());
        if (collect.getCreateTime() != null) {
            dto.setCreateTime(collect.getCreateTime().toString());
        }
        return dto;
    }

    @Override
    @Transactional
    public void remove(Long collectId, Long userId) {
        Collect collect = collectMapper.selectById(collectId);
        if (collect == null || !collect.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "收藏记录不存在");
        }
        collectMapper.deleteById(collectId);
        log.info("Bookmark removed: id={}", collectId);
    }

    @Override
    public PageResult<CollectDTO> list(Integer page, Integer size, Long userId) {
        // Query bookmark list
        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, userId)
               .orderByDesc(Collect::getCreateTime);

        Page<Collect> pageResult = collectMapper.selectPage(new Page<>(page, size), wrapper);
        List<Collect> collects = pageResult.getRecords();

        if (collects.isEmpty()) {
            return PageResult.of(pageResult.getTotal(), new ArrayList<>());
        }

        // Batch fetch chat records
        List<Long> recordIds = collects.stream()
                .map(Collect::getRecordId)
                .collect(Collectors.toList());
        List<ChatRecord> records = chatRecordMapper.selectBatchIds(recordIds);
        Map<Long, ChatRecord> recordMap = records.stream()
                .collect(Collectors.toMap(ChatRecord::getId, r -> r));

        // Assemble DTOs
        List<CollectDTO> dtos = collects.stream().map(c -> {
            CollectDTO dto = new CollectDTO();
            dto.setId(c.getId());
            dto.setRecordId(c.getRecordId());
            if (c.getCreateTime() != null) {
                dto.setCreateTime(c.getCreateTime().toString());
            }
            ChatRecord record = recordMap.get(c.getRecordId());
            if (record != null) {
                dto.setQuestion(truncate(record.getQuestion(), 100));
                dto.setAnswer(truncate(record.getAnswer(), 200));
            }
            return dto;
        }).collect(Collectors.toList());

        return PageResult.of(pageResult.getTotal(), dtos);
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() > maxLen ? text.substring(0, maxLen) + "..." : text;
    }
}
