package com.jty.bs.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jty.bs.common.BusinessException;
import com.jty.bs.common.PageResult;
import com.jty.bs.common.ResultCode;
import com.jty.bs.common.SystemConstant;
import com.jty.bs.module.user.dto.*;
import com.jty.bs.module.user.entity.User;
import com.jty.bs.module.user.mapper.UserMapper;
import com.jty.bs.module.user.service.UserService;
import com.jty.bs.security.JwtUtils;
import com.jty.bs.security.PasswordUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;

/**
 * User service implementation.
 * All mutations are @Transactional; queries are read-only by default.
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordUtils passwordUtils;

    @Resource
    private JwtUtils jwtUtils;

    @Override
    @Transactional
    public User register(RegisterDTO dto) {
        // Check username uniqueness
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "用户名已被注册");
        }

        // Build user entity
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordUtils.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setRole(SystemConstant.ROLE_USER);
        user.setStatus(SystemConstant.STATUS_ACTIVE);

        userMapper.insert(user);
        log.info("User registered: id={}, username={}", user.getId(), user.getUsername());
        return user;
    }

    @Override
    public LoginResultDTO login(LoginDTO dto) {
        // Find user by username
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        // Check account status
        if (user.getStatus() == SystemConstant.STATUS_DISABLED) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用，请联系管理员");
        }

        // Verify password
        if (!passwordUtils.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        // Generate JWT token
        String token = jwtUtils.generateToken(user.getId(), user.getRole());

        // Build response
        LoginResultDTO.UserInfo info = LoginResultDTO.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .build();

        log.info("User logged in: id={}, username={}", user.getId(), user.getUsername());
        return LoginResultDTO.builder().token(token).user(info).build();
    }

    @Override
    public ProfileDTO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return toProfileDTO(user);
    }

    @Override
    @Transactional
    public ProfileDTO updateProfile(Long userId, ProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAvatar(dto.getAvatar());
        userMapper.updateById(user);

        log.info("User profile updated: id={}", userId);
        return toProfileDTO(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, PasswordChangeDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        // Verify old password
        if (!passwordUtils.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "原密码错误");
        }

        // Update to new password
        user.setPassword(passwordUtils.encode(dto.getNewPassword()));
        userMapper.updateById(user);
        log.info("User password changed: id={}", userId);
    }

    @Override
    public PageResult<User> listUsers(Integer page, Integer size, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                   .or()
                   .like(User::getNickname, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> pageResult = userMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getTotal(), pageResult.getRecords());
    }

    @Override
    @Transactional
    public void updateStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("User status updated: id={}, status={}", userId, status);
    }

    /** Convert entity to profile DTO (never includes password) */
    private ProfileDTO toProfileDTO(User user) {
        ProfileDTO dto = new ProfileDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setAvatar(user.getAvatar());
        dto.setRole(user.getRole());
        if (user.getCreateTime() != null) {
            dto.setCreateTime(user.getCreateTime().toString());
        }
        return dto;
    }
}
