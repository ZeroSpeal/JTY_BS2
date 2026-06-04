package com.jty.bs.module.user.dto;

import lombok.Data;

import javax.validation.constraints.Size;

/**
 * User profile update request / response DTO.
 */
@Data
public class ProfileDTO {

    private Long id;
    private String username;
    private String role;

    @Size(max = 100, message = "昵称长度不能超过100个字符")
    private String nickname;

    private String email;
    private String phone;
    private String avatar;

    private String createTime;
}
