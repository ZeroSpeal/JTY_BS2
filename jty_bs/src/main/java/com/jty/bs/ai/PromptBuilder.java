package com.jty.bs.ai;

import com.jty.bs.ai.dto.AiMessage;
import com.jty.bs.common.SystemConstant;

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
 * Context window: includes up to {@link #MAX_HISTORY_MESSAGES} recent
 * Q&A pairs so the AI remembers the full conversation.
 */
public final class PromptBuilder {

    /** Maximum number of historical messages to include (Q&A pairs × 2) */
    private static final int MAX_HISTORY_MESSAGES = 40;

    private PromptBuilder() {}

    /**
     * Build the message list for AI API with conversation history.
     *
     * @param question         user's raw question
     * @param knowledgeContext retrieved knowledge base content (null if not using RAG)
     * @param roleType         AI role type (default/programming/study)
     * @param history          previous Q&A messages in this session (chronological order)
     * @return list of messages ready for the AI client
     */
    public static List<AiMessage> build(String question, String knowledgeContext,
                                         String roleType, List<AiMessage> history) {
        List<AiMessage> messages = new ArrayList<>();

        // 1. System prompt with role + knowledge context
        String systemPrompt = buildSystemPrompt(roleType);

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

    /** Build the system prompt based on the selected AI role */
    private static String buildSystemPrompt(String roleType) {
        switch (roleType != null ? roleType : SystemConstant.AI_ROLE_DEFAULT) {
            case SystemConstant.AI_ROLE_PROGRAMMING:
                return "你是一名经验丰富的编程专家助手。请用中文回答用户的编程相关问题，"
                        + "提供清晰、详细的代码示例和解释。如果涉及最佳实践或潜在的性能/安全问题，请一并指出。";

            case SystemConstant.AI_ROLE_STUDY:
                return "你是一名耐心、博学的学习助手。请用通俗易懂的中文解释复杂概念，"
                        + "善于使用比喻和举例帮助用户理解。回答应结构清晰、循序渐进。";

            default:
                return "你是一个智能知识库问答助手。请用中文回答用户的问题，"
                        + "回答应准确、简洁、有条理。如果用户的问题不明确，可以礼貌地请用户补充细节。";
        }
    }
}
