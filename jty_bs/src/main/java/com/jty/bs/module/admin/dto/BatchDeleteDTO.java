package com.jty.bs.module.admin.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Batch delete request DTO.
 */
@Data
public class BatchDeleteDTO {

    /** Entity type: "users" / "records" / "docs" */
    @NotNull(message = "类型不能为空")
    private String type;

    /** List of entity IDs to delete */
    @NotEmpty(message = "ID列表不能为空")
    private List<Long> ids;
}
