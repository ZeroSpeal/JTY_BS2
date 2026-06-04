package com.jty.bs.common;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Abstract base entity — all DB entities extend this to inherit:
 * - create_time / update_time (auto-filled by MyBatis-Plus MetaObjectHandler)
 * - deleted (logical-delete flag, auto-appended to WHERE clause)
 */
@Data
public abstract class BaseEntity implements Serializable {

    /** Logical delete flag: 0=normal, 1=deleted */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;

    /** Record creation time, auto-set on insert */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** Record last-update time, auto-set on insert and update */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
