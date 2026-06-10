package com.overtime.system.service;

import com.overtime.system.dto.UserDTO;
import com.overtime.system.entity.User;
import com.overtime.system.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return convertToDTO(user);
    }

    @Transactional
    public UserDTO createUser(UserDTO userDTO, String password) {
        if (userRepository.findByEmployeeNo(userDTO.getEmployeeNo()).isPresent()) {
            throw new RuntimeException("工号已存在");
        }

        User user = new User();
        user.setEmployeeNo(userDTO.getEmployeeNo());
        user.setName(userDTO.getName());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.Role.valueOf(userDTO.getRole()));
        user.setDepartment(userDTO.getDepartment());
        user.setPosition(userDTO.getPosition());

        user = userRepository.save(user);
        return convertToDTO(user);
    }

    @Transactional
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        user.setName(userDTO.getName());
        user.setRole(User.Role.valueOf(userDTO.getRole()));
        user.setDepartment(userDTO.getDepartment());
        user.setPosition(userDTO.getPosition());

        user = userRepository.save(user);
        return convertToDTO(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Transactional
    public void resetPassword(Long id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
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
