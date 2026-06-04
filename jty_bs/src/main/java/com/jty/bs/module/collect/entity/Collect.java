package com.jty.bs.module.collect.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jty.bs.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Bookmark/Collect entity — maps to "collect" table.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("collect")
public class Collect extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** User who bookmarked */
    private Long userId;

    /** Chat record being bookmarked */
    private Long recordId;
}
