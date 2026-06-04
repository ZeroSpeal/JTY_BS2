package com.jty.bs.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jty.bs.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * User entity — maps to "user" table.
 * Passwords are always BCrypt-encrypted before storage.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Login username (unique) */
    private String username;

    /** BCrypt hashed password — never return to frontend */
    private String password;

    /** Display nickname */
    private String nickname;

    /** Email address */
    private String email;

    /** Phone number */
    private String phone;

    /** Avatar image URL */
    private String avatar;

    /** Role: ADMIN or USER */
    private String role;

    /** Account status: 0=disabled, 1=active */
    private Integer status;
}
