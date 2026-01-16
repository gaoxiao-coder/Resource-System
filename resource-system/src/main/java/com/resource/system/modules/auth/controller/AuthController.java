package com.resource.system.modules.auth.controller;

import com.resource.system.common.result.Result;
import com.resource.system.modules.auth.dto.LoginRequest;
import com.resource.system.modules.auth.dto.LoginResponse;
import com.resource.system.modules.auth.dto.RegisterRequest;
import com.resource.system.modules.auth.service.AuthService;
import com.resource.system.modules.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        authService.logout(token);
        return Result.success();
    }

    @PostMapping("/refresh")
    public Result<LoginResponse> refreshToken(@RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        return Result.success(authService.refreshToken(token));
    }

    @GetMapping("/test-user")
    public Result<?> testUser(@RequestParam String username) {
        User user = authService.getUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    @GetMapping("/test-password")
    public Result<?> testPassword(@RequestParam String rawPassword, @RequestParam String encodedPassword) {
        org.springframework.security.crypto.password.PasswordEncoder passwordEncoder = 
            new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        boolean matches = passwordEncoder.matches(rawPassword, encodedPassword);
        return Result.success(matches);
    }
}
