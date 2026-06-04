package com.jty.bs.security;

import com.jty.bs.exception.types.UnauthorizedException;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT Authentication Interceptor.
 * - Reads "Authorization: Bearer <token>" header
 * - Validates token and extracts userId + role
 * - Stores in LoginUser ThreadLocal for the request duration
 * - Clears ThreadLocal in afterCompletion to prevent memory leaks
 *
 * Registered in WebMvcConfig for /api/** patterns,
 * excluding /api/user/register and /api/user/login.
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // Skip non-controller requests (e.g. static resources)
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // Extract token from Authorization header
        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            throw new UnauthorizedException("未登录，请先登录");
        }

        // Parse and validate
        Claims claims = jwtUtils.parseToken(token);
        if (claims == null) {
            throw new UnauthorizedException("登录已过期，请重新登录");
        }

        // Store user context for this request
        Long userId = jwtUtils.getUserId(claims);
        String role = jwtUtils.getRole(claims);
        LoginUser.set(userId, role);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        // CRITICAL: Clear ThreadLocal to prevent memory leaks
        LoginUser.clear();
    }

    /** Extract Bearer token from Authorization header */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
