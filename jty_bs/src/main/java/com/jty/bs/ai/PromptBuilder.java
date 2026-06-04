package com.jty.bs.ai;

import com.jty.bs.ai.dto.AiMessage;
import com.jty.bs.module.system.service.ApiConfigService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * Prompt builder — assembles system prompts with role context,
 * conversation history, and optional knowledge base content.
 *
 * Supports role switching:
 * - "default" → general assistant
 * - "programming" → programming expert
 * - "study" → study/learning assistant
 *
 * System prompts are loaded from ApiConfigService (DB-backed, user-customizable).
 * Context window: includes up to {@link #MAX_HISTORY_MESSAGES} recent
 * Q&A pairs so the AI remembers the full conversation.
 */
@Component
public class PromptBuilder {

    /** Maximum number of historical messages to include (Q&A pairs × 2) */
    private static final int MAX_HISTORY_MESSAGES = 40;

    @Resource
    private ApiConfigService apiConfigService;

    /**
     * Build the message list for AI API with conversation history.
     *
     * @param question         user's raw question
     * @param knowledgeContext retrieved knowledge base content (null if not using RAG)
     * @param roleType         AI role type (default/programming/study)
     * @param history          previous Q&A messages in this session (chronological order)
     * @return list of messages ready for the AI client
     */
    public List<AiMessage> build(String question, String knowledgeContext,
                                  String roleType, List<AiMessage> history) {
        List<AiMessage> messages = new ArrayList<>();

        // 1. System prompt — loaded from ApiConfigService (user-customizable per role)
        String systemPrompt = apiConfigService.getPrompt(roleType);

        if (knowledgeContext != null && !knowledgeContext.isEmpty()) {
            systemPrompt += "\n\n【参考知识库内容】\n" + knowledgeContext
                    + "\n请优先基于以上知识库内容回答问题。如果知识库内容不足以回答，再结合你自身的知识进行补充。";
        }

        messages.add(new AiMessage("system", systemPrompt));

        // 2. Conversation history (last N messages only, to stay within context window)
        if (history != null && !history.isEmpty()) {
            int start = Math.max(0, history.size() - MAX_HISTORY_MESSAGES);
            messages.addAll(history.subList(start, history.size()));
        }

        // 3. Current user question
        messages.add(new AiMessage("user", question));

        return messages;
    }
}
