package com.overtime.system.controller;

import com.overtime.system.common.ApiResponse;
import com.overtime.system.dto.LoginRequest;
import com.overtime.system.dto.LoginResponse;
import com.overtime.system.dto.UserDTO;
import com.overtime.system.service.AuthService;
import com.overtime.system.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    /** 返回当前登录用户，替代改造前只返回占位文案的空实现。 */
    @GetMapping("/me")
    public ApiResponse<UserDTO> getCurrentUser() {
        return ApiResponse.ok(authService.toDTO(SecurityUtils.currentUser()));
    }
}
