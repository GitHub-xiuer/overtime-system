package com.overtime.system.dto;

import com.overtime.system.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 调休单创建/更新请求。
 *
 * <p>注意：{@code hours} / {@code actualHours} 仅为兼容旧前端而保留，
 * 服务端一律重新计算，客户端传值会被忽略。
 */
@Data
public class LeaveCreateRequest {

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String applicantName;

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String contact;

    @Size(max = 30, message = "长度不能超过 30 个字符")
    private String leaveType;

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String location;

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String position;

    @NotNull(message = "不能为空")
    private LocalDate applyDate;

    @NotNull(message = "不能为空")
    private LocalDate leaveDate;

    private LocalDate leaveDateEnd;

    @NotBlank(message = "不能为空")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "必须为 HH:mm 格式")
    private String startTime;

    @NotBlank(message = "不能为空")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "必须为 HH:mm 格式")
    private String endTime;

    @Size(max = 1000, message = "长度不能超过 1000 个字符")
    private String reason;

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String workAgent;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private Double hours;

    private Double actualHours;

    /** 仅允许 DRAFT / PENDING，其余状态由审批流程驱动 */
    private ApplicationStatus status;
}
