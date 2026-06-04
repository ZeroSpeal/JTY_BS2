package com.jty.bs.module.user.service;

import com.jty.bs.common.PageResult;
import com.jty.bs.module.user.dto.*;
import com.jty.bs.module.user.entity.User;

/**
 * User business logic interface.
 */
public interface UserService {

    /** Register a new user — returns the created user (without password) */
    User register(RegisterDTO dto);

    /** Login — validates credentials and returns JWT token + user info */
    LoginResultDTO login(LoginDTO dto);

    /** Get current user's profile */
    ProfileDTO getProfile(Long userId);

    /** Update current user's profile (nickname, email, phone, avatar) */
    ProfileDTO updateProfile(Long userId, ProfileDTO dto);

    /** Change password — validates old password and updates to new */
    void changePassword(Long userId, PasswordChangeDTO dto);

    /** Admin: list users with pagination */
    PageResult<User> listUsers(Integer page, Integer size, String keyword);

    /** Admin: toggle user account status */
    void updateStatus(Long userId, Integer status);
}
