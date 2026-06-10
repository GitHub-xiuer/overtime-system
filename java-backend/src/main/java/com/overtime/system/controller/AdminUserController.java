package com.overtime.system.controller;

import com.overtime.system.dto.UserDTO;
import com.overtime.system.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping
    public ResponseEntity<UserDTO> createUser(@RequestBody Map<String, Object> request) {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmployeeNo((String) request.get("employeeNo"));
        userDTO.setName((String) request.get("name"));
        userDTO.setRole((String) request.get("role"));
        userDTO.setDepartment((String) request.get("department"));
        userDTO.setPosition((String) request.get("position"));
        
        String password = (String) request.get("password");
        if (password == null || password.isEmpty()) {
            password = "***REMOVED***";
        }

        return ResponseEntity.ok(userService.createUser(userDTO, password));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(userService.updateUser(id, userDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/reset-password")
    public ResponseEntity<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String newPassword = request.get("password");
        if (newPassword == null || newPassword.isEmpty()) {
            newPassword = "***REMOVED***";
        }
        userService.resetPassword(id, newPassword);
        return ResponseEntity.ok().build();
    }
}
