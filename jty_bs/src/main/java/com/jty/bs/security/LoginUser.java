package com.jty.bs.security;

import com.jty.bs.module.user.entity.User;
import lombok.Data;

/**
 * ThreadLocal holder for the currently authenticated user.
 * Set by JwtInterceptor before each request, accessible in
 * any service/controller layer via LoginUser.get().
 *
 * IMPORTANT: Cleared in JwtInterceptor.afterCompletion() to
 * prevent memory leaks in thread-pooled containers.
 */
public class LoginUser {

    private static final ThreadLocal<UserInfo> HOLDER = new ThreadLocal<>();

    private LoginUser() {}

    /** Store the current user for this request thread */
    public static void set(Long userId, String role) {
        UserInfo info = new UserInfo();
        info.setUserId(userId);
        info.setRole(role);
        HOLDER.set(info);
    }

    /** Retrieve the current user; returns null if not logged in */
    public static UserInfo get() {
        return HOLDER.get();
    }

    /** Must be called in afterCompletion to avoid memory leaks */
    public static void clear() {
        HOLDER.remove();
    }

    @Data
    public static class UserInfo {
        private Long userId;
        private String role;
    }
}
