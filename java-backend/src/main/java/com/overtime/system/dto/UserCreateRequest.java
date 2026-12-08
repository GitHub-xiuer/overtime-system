package com.overtime.system.dto;

import com.overtime.system.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增用户请求。密码改为必填，不再静默使用 "***REMOVED***" 作为初始密码。
 */
@Data
public class UserCreateRequest {

    @NotBlank(message = "不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_-]{2,20}$", message = "只能是 2-20 位字母、数字、下划线或短横线")
    private String employeeNo;

    @NotBlank(message = "不能为空")
    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String name;

    @NotBlank(message = "不能为空")
    @Size(min = 6, max = 32, message = "长度需为 6-32 位")
    private String password;

    @NotNull(message = "不能为空")
    private User.Role role;

    @NotBlank(message = "不能为空")
    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String department;

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String position;
}
