package com.overtime.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员重置密码请求。新密码由调用方显式指定，不再硬编码默认值。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "不能为空")
    @Size(min = 6, max = 32, message = "长度需为 6-32 位")
    private String password;
}
