package com.jty.bs.module.admin.service;

import com.jty.bs.common.PageResult;
import com.jty.bs.module.admin.dto.StatsDTO;
import com.jty.bs.module.chat.entity.ChatRecord;
import com.jty.bs.module.knowledge.entity.KnowledgeDoc;
import com.jty.bs.module.user.entity.User;

import java.util.List;

/**
 * Admin business logic interface.
 */
public interface AdminService {

    /** Daily user registration count for the past N days */
    List<StatsDTO> userRegistrationStats(int days);

    /** Daily chat record count for the past N days */
    List<StatsDTO> chatRecordStats(int days);

    /** Paginated user list (all users) */
    PageResult<User> listUsers(Integer page, Integer size, String keyword);

    /** Toggle user status */
    void updateUserStatus(Long userId, Integer status);

    /** Paginated chat record list (all users) */
    PageResult<ChatRecord> listChatRecords(Integer page, Integer size, Long userId, String keyword);

    /** Paginated knowledge doc list (all users) */
    PageResult<KnowledgeDoc> listKnowledgeDocs(Integer page, Integer size, Long userId, String keyword);

    /** Batch delete entities */
    void batchDelete(String type, List<Long> ids);
}
