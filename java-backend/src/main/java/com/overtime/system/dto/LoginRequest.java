package com.overtime.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "不能为空")
    @Size(max = 32, message = "长度不能超过 32 个字符")
    private String employeeNo;

    @NotBlank(message = "不能为空")
    @Size(max = 64, message = "长度不能超过 64 个字符")
    private String password;
}
