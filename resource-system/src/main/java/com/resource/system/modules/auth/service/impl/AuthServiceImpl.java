package com.resource.system.modules.auth.service.impl;

import com.resource.system.common.exception.BusinessException;
import com.resource.system.common.result.ResultCode;
import com.resource.system.modules.auth.dto.LoginRequest;
import com.resource.system.modules.auth.dto.LoginResponse;
import com.resource.system.modules.auth.dto.RegisterRequest;
import com.resource.system.modules.auth.service.AuthService;
import com.resource.system.modules.user.entity.Role;
import com.resource.system.modules.user.entity.User;
import com.resource.system.modules.user.entity.UserRole;
import com.resource.system.modules.user.mapper.UserMapper;
import com.resource.system.modules.user.mapper.UserRoleMapper;
import com.resource.system.modules.user.service.RoleService;
import com.resource.system.security.service.TokenCacheService;
import com.resource.system.security.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final RoleService roleService;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final TokenCacheService tokenCacheService;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND.getCode(), "用户名或密码错误");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR.getCode(), "用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            throw new BusinessException(ResultCode.USER_DISABLED.getCode(), "用户已被禁用");
        }

        List<Role> roles = roleService.getRolesByUserId(user.getId());
        List<String> roleCodes = roles.stream()
                .map(Role::getCode)
                .collect(Collectors.toList());

        String accessToken = jwtUtils.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtils.generateRefreshToken(user.getId(), user.getUsername());

        tokenCacheService.cacheUser(user.getId(), user);

        log.info("用户登录成功: {}", user.getUsername());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(7200)
                .userInfo(LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .roles(roleCodes)
                        .build())
                .build();
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        User existingUser = userMapper.selectByUsername(request.getUsername());
        if (existingUser != null) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(1);

        userMapper.insert(user);

        Role defaultRole = roleService.getByCode("USER");
        if (defaultRole != null && defaultRole.getStatus() == 1) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(defaultRole.getId());
            userRoleMapper.insert(userRole);
        }

        log.info("用户注册成功: {}", user.getUsername());
    }

    @Override
    public void logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token != null && jwtUtils.validateToken(token)) {
            Long userId = jwtUtils.getUserIdFromToken(token);
            tokenCacheService.addToBlacklist(token);
            tokenCacheService.evictUser(userId);
            log.info("用户登出成功, userId: {}", userId);
        }
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        if (refreshToken != null && refreshToken.startsWith("Bearer ")) {
            refreshToken = refreshToken.substring(7);
        }

        if (!jwtUtils.validateToken(refreshToken)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "无效的刷新Token");
        }

        if (jwtUtils.isTokenExpired(refreshToken)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "刷新Token已过期");
        }

        Long userId = jwtUtils.getUserIdFromToken(refreshToken);
        String username = jwtUtils.getUsernameFromToken(refreshToken);

        if (tokenCacheService.isInBlacklist(refreshToken)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "Token已在黑名单中");
        }

        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户不存在或已被禁用");
        }

        List<Role> roles = roleService.getRolesByUserId(userId);
        List<String> roleCodes = roles.stream()
                .map(Role::getCode)
                .collect(Collectors.toList());

        String newAccessToken = jwtUtils.generateToken(userId, username);
        String newRefreshToken = jwtUtils.generateRefreshToken(userId, username);

        tokenCacheService.cacheUser(userId, user);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(7200)
                .userInfo(LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .roles(roleCodes)
                        .build())
                .build();
    }

    @Override
    public User getUserByToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token == null || !jwtUtils.validateToken(token)) {
            return null;
        }

        Long userId = jwtUtils.getUserIdFromToken(token);

        if (tokenCacheService.isInBlacklist(token)) {
            return null;
        }

        User cachedUser = tokenCacheService.getCachedUser(userId);
        if (cachedUser != null) {
            return cachedUser;
        }

        User user = userMapper.selectById(userId);
        if (user != null) {
            tokenCacheService.cacheUser(userId, user);
        }

        return user;
    }

    @Override
    public User getUserByUsername(String username) {
        log.info("查询用户: {}", username);
        User user = userMapper.selectByUsername(username);
        log.info("查询结果: {}", user);
        return user;
    }
}
