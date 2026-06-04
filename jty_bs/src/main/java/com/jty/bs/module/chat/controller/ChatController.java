package com.jty.bs.module.chat.controller;

import com.jty.bs.common.Result;
import com.jty.bs.module.chat.dto.*;
import com.jty.bs.module.chat.entity.ChatSession;
import com.jty.bs.module.chat.entity.ChatShare;
import com.jty.bs.module.chat.mapper.ChatSessionMapper;
import com.jty.bs.module.chat.mapper.ChatShareMapper;
import com.jty.bs.module.chat.service.ChatService;
import com.jty.bs.security.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Chat Controller — all endpoints require JWT authentication.
 * Handles session CRUD, the core Q&A flow, and history loading.
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Resource
    private ChatService chatService;

    @Resource
    private ChatShareMapper shareMapper;

    @Resource
    private ChatSessionMapper sessionMapper;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    /** List current user's sessions */
    @GetMapping("/sessions")
    public Result<List<SessionDTO>> listSessions() {
        Long userId = LoginUser.get().getUserId();
        List<SessionDTO> sessions = chatService.listSessions(userId);
        return Result.success(sessions);
    }

    /** Create a new session */
    @PostMapping("/sessions")
    public Result<SessionDTO> createSession(@RequestBody SessionDTO dto) {
        Long userId = LoginUser.get().getUserId();
        SessionDTO session = chatService.createSession(userId, dto.getTitle());
        return Result.success(session);
    }

    /** Rename a session */
    @PutMapping("/sessions/{id}")
    public Result<SessionDTO> renameSession(@PathVariable Long id, @RequestBody SessionDTO dto) {
        Long userId = LoginUser.get().getUserId();
        SessionDTO updated = chatService.renameSession(id, userId, dto.getTitle());
        return Result.success(updated);
    }

    /** Delete a session and its records */
    @DeleteMapping("/sessions/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        Long userId = LoginUser.get().getUserId();
        chatService.deleteSession(id, userId);
        return Result.ok("会话已删除");
    }

    /** Core Q&A endpoint: ask question → get AI reply */
    @PostMapping("/ask")
    public Result<ChatReplyDTO> ask(@Valid @RequestBody ChatAskDTO dto) {
        Long userId = LoginUser.get().getUserId();
        ChatReplyDTO reply = chatService.ask(dto, userId);
        return Result.success(reply);
    }

    /** Load history records for a session */
    @GetMapping("/records/{sessionId}")
    public Result<List<ChatRecordDTO>> getRecords(@PathVariable Long sessionId) {
        Long userId = LoginUser.get().getUserId();
        List<ChatRecordDTO> records = chatService.getRecords(sessionId, userId);
        return Result.success(records);
    }

    /** Export a session as a downloadable Markdown file */
    @GetMapping("/sessions/{id}/export")
    public ResponseEntity<byte[]> exportSession(@PathVariable Long id) {
        Long userId = LoginUser.get().getUserId();
        List<ChatRecordDTO> records = chatService.getRecords(id, userId);

        String title = "Conversation #" + id;
        StringBuilder md = new StringBuilder();
        md.append("# ").append(title).append("\n\n");
        md.append("> Exported at ").append(java.time.LocalDateTime.now()).append("\n\n---\n\n");

        for (ChatRecordDTO r : records) {
            md.append("### You\n\n").append(r.getQuestion()).append("\n\n");
            md.append("### AI\n\n").append(r.getAnswer()).append("\n\n---\n\n");
        }

        byte[] bytes = md.toString().getBytes(StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "conversation_" + id + ".md");

        return ResponseEntity.ok().headers(headers).body(bytes);
    }

    /**
     * Streaming Q&A endpoint — returns SSE (Server-Sent Events).
     * The AI response is streamed token-by-token to the frontend.
     */
    @PostMapping("/ask-stream")
    public SseEmitter askStream(@Valid @RequestBody ChatAskDTO dto) {
        Long userId = LoginUser.get().getUserId();
        SseEmitter emitter = new SseEmitter(120_000L); // 2-minute timeout

        executor.execute(() -> {
            try {
                ChatReplyDTO reply = chatService.askStream(dto, userId, chunk -> {
                    try {
                        emitter.send(SseEmitter.event()
                                .name("chunk")
                                .data(chunk));
                    } catch (Exception e) {
                        log.error("Failed to send SSE chunk: {}", e.getMessage());
                    }
                });

                // Send completion event with recordId
                emitter.send(SseEmitter.event()
                        .name("done")
                        .data(reply.getRecordId()));

                emitter.complete();
            } catch (Exception e) {
                log.error("Streaming ask failed: {}", e.getMessage());
                try {
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data(e.getMessage()));
                } catch (Exception ignored) {}
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    /** Create a share link for a session */
    @PostMapping("/sessions/{id}/share")
    public Result<ShareDTO> shareSession(@PathVariable Long id) {
        Long userId = LoginUser.get().getUserId();

        // Verify session belongs to user
        ChatSession session = sessionMapper.selectById(id);
        if (session == null || !session.getUserId().equals(userId)) {
            return Result.error(404, "会话不存在");
        }

        // Generate unique token
        String token = UUID.randomUUID().toString().replace("-", "");

        ChatShare share = new ChatShare();
        share.setSessionId(id);
        share.setUserId(userId);
        share.setToken(token);
        // Expires in 7 days by default
        share.setExpireTime(LocalDateTime.now().plusDays(7));
        shareMapper.insert(share);

        ShareDTO dto = new ShareDTO();
        dto.setToken(token);
        dto.setShareUrl("/share/" + token);
        return Result.success(dto);
    }
}
