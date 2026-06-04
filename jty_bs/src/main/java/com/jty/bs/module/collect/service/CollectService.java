package com.jty.bs.module.collect.service;

import com.jty.bs.common.PageResult;
import com.jty.bs.module.collect.dto.CollectDTO;

/**
 * Collect/Bookmark business logic interface.
 */
public interface CollectService {

    /** Bookmark a chat record */
    CollectDTO add(Long recordId, Long userId);

    /** Remove a bookmark */
    void remove(Long collectId, Long userId);

    /** List bookmarks with pagination */
    PageResult<CollectDTO> list(Integer page, Integer size, Long userId);
}
