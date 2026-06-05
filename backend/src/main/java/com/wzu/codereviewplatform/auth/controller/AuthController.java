package com.wzu.codereviewplatform.auth.controller;

import com.wzu.codereviewplatform.auth.dto.LoginRequest;
import com.wzu.codereviewplatform.auth.dto.LoginResponse;
import com.wzu.codereviewplatform.auth.service.AuthService;
import com.wzu.codereviewplatform.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<LoginResponse> me(Authentication authentication) {
        return ApiResponse.success(authService.me(authentication.getName()));
    }
}
