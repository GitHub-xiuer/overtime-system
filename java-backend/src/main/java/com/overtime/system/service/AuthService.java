package com.overtime.system.service;

import com.overtime.system.dto.LoginRequest;
import com.overtime.system.dto.LoginResponse;
import com.overtime.system.dto.UserDTO;
import com.overtime.system.entity.User;
import com.overtime.system.repository.UserRepository;
import com.overtime.system.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmployeeNo(request.getEmployeeNo())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        String token = jwtTokenProvider.generateToken(user.getEmployeeNo(), user.getRole().name());

        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setEmployeeNo(user.getEmployeeNo());
        userDTO.setName(user.getName());
        userDTO.setRole(user.getRole().name());
        userDTO.setDepartment(user.getDepartment());
        userDTO.setPosition(user.getPosition());

        return new LoginResponse(token, userDTO);
    }

    public User getCurrentUser(String employeeNo) {
        return userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}
