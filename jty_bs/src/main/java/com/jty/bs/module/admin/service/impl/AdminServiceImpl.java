package com.jty.bs.module.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jty.bs.common.BusinessException;
import com.jty.bs.common.PageResult;
import com.jty.bs.common.ResultCode;
import com.jty.bs.module.admin.dto.StatsDTO;
import com.jty.bs.module.admin.service.AdminService;
import com.jty.bs.module.chat.entity.ChatRecord;
import com.jty.bs.module.chat.mapper.ChatRecordMapper;
import com.jty.bs.module.knowledge.entity.KnowledgeDoc;
import com.jty.bs.module.knowledge.mapper.KnowledgeDocMapper;
import com.jty.bs.module.user.entity.User;
import com.jty.bs.module.user.mapper.UserMapper;
import com.jty.bs.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin service implementation — statistics, global management, batch operations.
 */
@Slf4j
@Service
public class AdminServiceImpl implements AdminService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private ChatRecordMapper chatRecordMapper;

    @Resource
    private KnowledgeDocMapper knowledgeDocMapper;

    @Override
    public List<StatsDTO> userRegistrationStats(int days) {
        // Generate all dates in the range
        List<String> allDates = DateUtils.lastNDays(days);
        Map<String, Long> dateCountMap = new LinkedHashMap<>();
        for (String d : allDates) dateCountMap.put(d, 0L);

        // Query actual counts from DB
        List<Map<String, Object>> dbResults = queryStats("user", days);
        for (Map<String, Object> row : dbResults) {
            String date = row.get("date").toString();
            Long count = ((Number) row.get("count")).longValue();
            dateCountMap.put(date, count);
        }

        return dateCountMap.entrySet().stream()
                .map(e -> new StatsDTO(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsDTO> chatRecordStats(int days) {
        List<String> allDates = DateUtils.lastNDays(days);
        Map<String, Long> dateCountMap = new LinkedHashMap<>();
        for (String d : allDates) dateCountMap.put(d, 0L);

        List<Map<String, Object>> dbResults = queryStats("chat_record", days);
        for (Map<String, Object> row : dbResults) {
            String date = row.get("date").toString();
            Long count = ((Number) row.get("count")).longValue();
            dateCountMap.put(date, count);
        }

        return dateCountMap.entrySet().stream()
                .map(e -> new StatsDTO(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * Generic stats query — groups by DATE(create_time).
     * Uses raw SQL via MyBatis-Plus for aggregation queries.
     */
    private List<Map<String, Object>> queryStats(String tableName, int days) {
        // Simple approach: query all records in range and aggregate in-memory
        // For production, use GROUP BY DATE(create_time) SQL
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            // Query using base mapper's selectMaps
            if ("user".equals(tableName)) {
                LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
                wrapper.apply("DATE(create_time) >= DATE_SUB(CURDATE(), INTERVAL {0} DAY)", days);
                List<Map<String, Object>> maps = userMapper.selectMaps(wrapper);
                // Aggregate by date
                Map<String, Long> agg = new HashMap<>();
                for (Map<String, Object> m : maps) {
                    Object ts = m.get("create_time");
                    if (ts != null) {
                        String date = ts.toString().substring(0, 10);
                        agg.merge(date, 1L, Long::sum);
                    }
                }
                for (Map.Entry<String, Long> e : agg.entrySet()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("date", e.getKey());
                    row.put("count", e.getValue());
                    result.add(row);
                }
            } else if ("chat_record".equals(tableName)) {
                LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
                wrapper.apply("DATE(create_time) >= DATE_SUB(CURDATE(), INTERVAL {0} DAY)", days);
                List<Map<String, Object>> maps = chatRecordMapper.selectMaps(wrapper);
                Map<String, Long> agg = new HashMap<>();
                for (Map<String, Object> m : maps) {
                    Object ts = m.get("create_time");
                    if (ts != null) {
                        String date = ts.toString().substring(0, 10);
                        agg.merge(date, 1L, Long::sum);
                    }
                }
                for (Map.Entry<String, Long> e : agg.entrySet()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("date", e.getKey());
                    row.put("count", e.getValue());
                    result.add(row);
                }
            }
        } catch (Exception e) {
            log.warn("Stats query failed: {}", e.getMessage());
        }
        return result;
    }

    @Override
    public PageResult<User> listUsers(Integer page, Integer size, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                   .or()
                   .like(User::getNickname, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> pageResult = userMapper.selectPage(new Page<>(page, size), wrapper);
        // Clear passwords
        pageResult.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(pageResult.getTotal(), pageResult.getRecords());
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("Admin updated user status: userId={}, status={}", userId, status);
    }

    @Override
    public PageResult<ChatRecord> listChatRecords(Integer page, Integer size, Long userId, String keyword) {
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(ChatRecord::getUserId, userId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(ChatRecord::getQuestion, keyword)
                             .or()
                             .like(ChatRecord::getAnswer, keyword));
        }
        wrapper.orderByDesc(ChatRecord::getCreateTime);
        Page<ChatRecord> pageResult = chatRecordMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getTotal(), pageResult.getRecords());
    }

    @Override
    public PageResult<KnowledgeDoc> listKnowledgeDocs(Integer page, Integer size, Long userId, String keyword) {
        LambdaQueryWrapper<KnowledgeDoc> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(KnowledgeDoc::getUserId, userId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(KnowledgeDoc::getTitle, keyword)
                   .or()
                   .like(KnowledgeDoc::getContent, keyword);
        }
        wrapper.orderByDesc(KnowledgeDoc::getCreateTime);
        Page<KnowledgeDoc> pageResult = knowledgeDocMapper.selectPage(new Page<>(page, size), wrapper);
        // Clear content for list view
        pageResult.getRecords().forEach(d -> d.setContent(null));
        return PageResult.of(pageResult.getTotal(), pageResult.getRecords());
    }

    @Override
    @Transactional
    public void batchDelete(String type, List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;

        switch (type) {
            case "users":
                userMapper.deleteBatchIds(ids);
                log.info("Admin batch-deleted users: count={}", ids.size());
                break;
            case "records":
                chatRecordMapper.deleteBatchIds(ids);
                log.info("Admin batch-deleted chat records: count={}", ids.size());
                break;
            case "docs":
                knowledgeDocMapper.deleteBatchIds(ids);
                log.info("Admin batch-deleted knowledge docs: count={}", ids.size());
                break;
            default:
                throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的操作类型: " + type);
        }
    }
}
