package com.jty.bs.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Paginated query result wrapper.
 * Used by all list endpoints that support pagination.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /** Total number of records matching the query */
    private Long total;

    /** Current page of records */
    private List<T> records;

    public static <T> PageResult<T> of(Long total, List<T> records) {
        return new PageResult<>(total, records);
    }
}
