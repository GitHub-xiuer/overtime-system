package com.overtime.system.controller;

import com.overtime.system.dto.LoginRequest;
import com.overtime.system.dto.LoginResponse;
import com.overtime.system.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(Map.of("message", "无效的认证信息"));
        }
        String token = authHeader.substring(7);
        // 从token中获取员工号
        // 这里简化处理，实际应该解析token
        return ResponseEntity.ok(Map.of("message", "用户信息"));
    }
}
