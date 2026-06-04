package com.jty.bs.module.chat.service;

import com.jty.bs.module.chat.dto.*;

import java.util.List;

/**
 * Chat business logic interface.
 */
public interface ChatService {

    /** List all sessions for a user, ordered by update_time desc */
    List<SessionDTO> listSessions(Long userId);

    /** Create a new session */
    SessionDTO createSession(Long userId, String title);

    /** Rename a session */
    SessionDTO renameSession(Long sessionId, Long userId, String title);

    /** Delete a session and its records */
    void deleteSession(Long sessionId, Long userId);

    /** Core Q&A: create session if needed, call AI, save record, return reply */
    ChatReplyDTO ask(ChatAskDTO dto, Long userId);

    /** Streaming Q&A: same as ask() but sends chunks via SSE callback */
    ChatReplyDTO askStream(ChatAskDTO dto, Long userId, java.util.function.Consumer<String> onChunk);

    /** Load all chat records for a session */
    List<ChatRecordDTO> getRecords(Long sessionId, Long userId);
}
