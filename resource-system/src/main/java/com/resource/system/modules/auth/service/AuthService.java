package com.resource.system.modules.auth.service;

import com.resource.system.modules.auth.dto.LoginRequest;
import com.resource.system.modules.auth.dto.LoginResponse;
import com.resource.system.modules.auth.dto.RegisterRequest;
import com.resource.system.modules.user.entity.User;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void register(RegisterRequest request);

    void logout(String token);

    LoginResponse refreshToken(String refreshToken);

    User getUserByToken(String token);

    User getUserByUsername(String username);
}
