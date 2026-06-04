package com.jty.bs.module.user.controller;

import com.jty.bs.common.Result;
import com.jty.bs.module.user.dto.*;
import com.jty.bs.module.user.entity.User;
import com.jty.bs.module.user.service.UserService;
import com.jty.bs.security.LoginUser;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * User Controller — handles registration, login, profile, and password.
 * /api/user/register and /api/user/login are public (excluded from JWT interceptor).
 * All other endpoints require JWT authentication.
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    /** Public: Register a new account */
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterDTO dto) {
        User user = userService.register(dto);
        // Never leak the password
        user.setPassword(null);
        return Result.success("注册成功", user);
    }

    /** Public: Login — returns JWT token */
    @PostMapping("/login")
    public Result<LoginResultDTO> login(@Valid @RequestBody LoginDTO dto) {
        LoginResultDTO result = userService.login(dto);
        return Result.success("登录成功", result);
    }

    /** Get current user's profile */
    @GetMapping("/profile")
    public Result<ProfileDTO> getProfile() {
        Long userId = LoginUser.get().getUserId();
        ProfileDTO profile = userService.getProfile(userId);
        return Result.success(profile);
    }

    /** Update current user's profile */
    @PutMapping("/profile")
    public Result<ProfileDTO> updateProfile(@Valid @RequestBody ProfileDTO dto) {
        Long userId = LoginUser.get().getUserId();
        ProfileDTO updated = userService.updateProfile(userId, dto);
        return Result.success("个人信息更新成功", updated);
    }

    /** Change password */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeDTO dto) {
        Long userId = LoginUser.get().getUserId();
        userService.changePassword(userId, dto);
        return Result.ok("密码修改成功");
    }
}
