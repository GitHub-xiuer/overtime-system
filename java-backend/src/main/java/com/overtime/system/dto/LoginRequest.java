package com.overtime.system.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String employeeNo;
    private String password;
}
