package com.jty.bs.module.collect.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jty.bs.module.collect.entity.Collect;
import org.apache.ibatis.annotations.Mapper;

/**
 * Collect Mapper — inherits all CRUD from BaseMapper.
 * Join queries with chat_record are handled in the service layer.
 */
@Mapper
public interface CollectMapper extends BaseMapper<Collect> {
}
