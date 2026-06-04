package com.jty.bs.module.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jty.bs.ai.DeepSeekClient;
import com.jty.bs.ai.PromptBuilder;
import com.jty.bs.ai.dto.AiMessage;
import com.jty.bs.ai.dto.AiResponseDTO;
import com.jty.bs.common.BusinessException;
import com.jty.bs.common.ResultCode;
import com.jty.bs.module.chat.dto.*;
import com.jty.bs.module.chat.entity.ChatRecord;
import com.jty.bs.module.chat.entity.ChatSession;
import com.jty.bs.module.chat.mapper.ChatRecordMapper;
import com.jty.bs.module.chat.mapper.ChatSessionMapper;
import com.jty.bs.module.chat.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Chat service implementation — core business logic for AI conversation.
 * Orchestrates: session management → prompt assembly → DeepSeek API call → record persistence.
 */
@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    @Resource
    private ChatSessionMapper sessionMapper;

    @Resource
    private ChatRecordMapper recordMapper;

    @Resource
    private DeepSeekClient deepSeekClient;

    /** Placeholder — will be replaced by KnowledgeService in Phase 4 */
    @Resource(name = "knowledgeServiceProxy")
    private KnowledgeContextProvider knowledgeProvider;

    @Override
    public List<SessionDTO> listSessions(Long userId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getUserId, userId)
               .orderByDesc(ChatSession::getUpdateTime);
        return sessionMapper.selectList(wrapper).stream()
                .map(this::toSessionDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SessionDTO createSession(Long userId, String title) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title != null ? title : "New Chat");
        sessionMapper.insert(session);
        return toSessionDTO(session);
    }

    @Override
    @Transactional
    public SessionDTO renameSession(Long sessionId, Long userId, String title) {
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
        }
        session.setTitle(title);
        sessionMapper.updateById(session);
        return toSessionDTO(session);
    }

    @Override
    @Transactional
    public void deleteSession(Long sessionId, Long userId) {
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
        }
        // Delete all records in this session
        LambdaUpdateWrapper<ChatRecord> recordWrapper = new LambdaUpdateWrapper<>();
        recordWrapper.eq(ChatRecord::getSessionId, sessionId);
        recordMapper.delete(recordWrapper);
        // Delete the session itself
        sessionMapper.deleteById(sessionId);
        log.info("Session deleted: id={}, userId={}", sessionId, userId);
    }

    @Override
    @Transactional
    public ChatReplyDTO ask(ChatAskDTO dto, Long userId) {
        // Step 1: Get or create session
        ChatSession session;
        boolean isNewSession = (dto.getSessionId() == null || dto.getSessionId() == 0);

        if (isNewSession) {
            // Create new session — title = truncated question
            String title = dto.getQuestion().length() > 30
                    ? dto.getQuestion().substring(0, 30) + "..."
                    : dto.getQuestion();
            session = new ChatSession();
            session.setUserId(userId);
            session.setTitle(title);
            sessionMapper.insert(session);
        } else {
            session = sessionMapper.selectById(dto.getSessionId());
            if (session == null || !session.getUserId().equals(userId)) {
                throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
            }
        }

        // Step 2: Retrieve knowledge context if RAG mode is enabled
        String knowledgeContext = null;
        if (Boolean.TRUE.equals(dto.getUseKnowledge())) {
            knowledgeContext = knowledgeProvider.searchRelevant(userId, dto.getQuestion());
        }

        // Step 3: Build prompt and call DeepSeek
        List<AiMessage> messages = PromptBuilder.build(
                dto.getQuestion(), knowledgeContext, dto.getRoleType());

        String answer;
        try {
            AiResponseDTO aiResponse = deepSeekClient.chat(messages);
            answer = aiResponse != null ? aiResponse.getAnswer() : "";
            if (answer == null || answer.isEmpty()) {
                answer = "[AI服务返回了空内容，请重试]";
            }
        } catch (Exception e) {
            log.error("DeepSeek API call failed: {}", e.getMessage());
            answer = "[AI服务调用失败] " + e.getMessage();
        }

        // Step 4: Save Q&A record
        ChatRecord record = new ChatRecord();
        record.setSessionId(session.getId());
        record.setUserId(userId);
        record.setQuestion(dto.getQuestion());
        record.setAnswer(answer);
        recordMapper.insert(record);

        // Step 5: Update session update_time
        sessionMapper.updateById(session);

        // Step 6: Build response
        return ChatReplyDTO.builder()
                .recordId(record.getId())
                .answer(answer)
                .sessionTitle(session.getTitle())
                .build();
    }

    @Override
    public List<ChatRecordDTO> getRecords(Long sessionId, Long userId) {
        // Verify session belongs to user
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
        }

        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRecord::getSessionId, sessionId)
               .orderByAsc(ChatRecord::getCreateTime);
        return recordMapper.selectList(wrapper).stream()
                .map(this::toRecordDTO)
                .collect(Collectors.toList());
    }

    // ---- DTO Converters ----

    private SessionDTO toSessionDTO(ChatSession session) {
        SessionDTO dto = new SessionDTO();
        dto.setId(session.getId());
        dto.setTitle(session.getTitle());
        dto.setUpdateTime(session.getUpdateTime() != null
                ? session.getUpdateTime().toString() : null);
        return dto;
    }

    private ChatRecordDTO toRecordDTO(ChatRecord record) {
        ChatRecordDTO dto = new ChatRecordDTO();
        dto.setId(record.getId());
        dto.setSessionId(record.getSessionId());
        dto.setQuestion(record.getQuestion());
        dto.setAnswer(record.getAnswer());
        dto.setCreateTime(record.getCreateTime() != null
                ? record.getCreateTime().toString() : null);
        return dto;
    }

    /**
     * Proxy interface for knowledge context retrieval.
     * Defaults to a no-op implementation; overridden by KnowledgeService in Phase 4.
     */
    public interface KnowledgeContextProvider {
        default String searchRelevant(Long userId, String question) {
            return null; // No-op until Phase 4
        }
    }
}
