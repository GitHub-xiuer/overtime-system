package com.overtime.system.dto;

import com.overtime.system.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改用户请求。工号与密码不在此接口修改。
 */
@Data
public class UserUpdateRequest {

    @NotBlank(message = "不能为空")
    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String name;

    @NotNull(message = "不能为空")
    private User.Role role;

    @NotBlank(message = "不能为空")
    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String department;

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String position;
}
