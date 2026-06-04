package com.jty.bs.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jty.bs.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * User Mapper — inherits all CRUD from MyBatis-Plus BaseMapper.
 * Custom queries can be added here or via XML.
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
