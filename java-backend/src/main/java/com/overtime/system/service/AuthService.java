package com.overtime.system.service;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;
import com.overtime.system.dto.LoginRequest;
import com.overtime.system.dto.LoginResponse;
import com.overtime.system.dto.UserDTO;
import com.overtime.system.entity.User;
import com.overtime.system.repository.UserRepository;
import com.overtime.system.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmployeeNo(request.getEmployeeNo())
                // 用户不存在与密码错误返回同一提示，避免工号被枚举
                .orElseThrow(() -> new BusinessException(ErrorCode.PASSWORD_ERROR));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        String token = jwtTokenProvider.generateToken(user.getEmployeeNo(), user.getRole().name());
        return new LoginResponse(token, toDTO(user));
    }

    public UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmployeeNo(user.getEmployeeNo());
        dto.setName(user.getName());
        dto.setRole(user.getRole().name());
        dto.setDepartment(user.getDepartment());
        dto.setPosition(user.getPosition());
        return dto;
    }
}
