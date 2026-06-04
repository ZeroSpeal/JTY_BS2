package com.jty.bs.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jty.bs.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * System configuration key-value entity.
 * Stores runtime-configurable settings like API URL/Key/Model.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system_config")
public class SystemConfig extends BaseEntity {

    /** Configuration key, e.g. "deepseek.api.url" */
    private String configKey;

    /** Configuration value */
    private String configValue;
}
