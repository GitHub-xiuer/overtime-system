package com.overtime.system.service;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;
import com.overtime.system.dto.ResetPasswordRequest;
import com.overtime.system.dto.UserCreateRequest;
import com.overtime.system.dto.UserDTO;
import com.overtime.system.dto.UserUpdateRequest;
import com.overtime.system.entity.User;
import com.overtime.system.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        return convertToDTO(load(id));
    }

    @Transactional
    public UserDTO createUser(UserCreateRequest request) {
        if (userRepository.findByEmployeeNo(request.getEmployeeNo()).isPresent()) {
            throw new BusinessException(ErrorCode.EMPLOYEE_NO_EXISTS);
        }

        User user = new User();
        user.setEmployeeNo(request.getEmployeeNo());
        user.setName(request.getName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setDepartment(request.getDepartment());
        user.setPosition(request.getPosition());

        return convertToDTO(userRepository.save(user));
    }

    @Transactional
    public UserDTO updateUser(Long id, UserUpdateRequest request) {
        User user = load(id);
        user.setName(request.getName());
        user.setRole(request.getRole());
        user.setDepartment(request.getDepartment());
        user.setPosition(request.getPosition());
        return convertToDTO(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id, User currentUser) {
        if (Objects.equals(id, currentUser.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "不能删除当前登录账号");
        }
        User user = load(id);
        if (user.getRole() == User.Role.ADMIN && countAdmins() <= 1) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "系统至少需要保留一名管理员");
        }
        userRepository.delete(user);
    }

    @Transactional
    public void resetPassword(Long id, ResetPasswordRequest request) {
        User user = load(id);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }

    private User load(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private long countAdmins() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == User.Role.ADMIN)
                .count();
    }

    private UserDTO convertToDTO(User user) {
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
