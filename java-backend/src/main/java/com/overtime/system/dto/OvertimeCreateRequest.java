package com.overtime.system.dto;

import com.overtime.system.entity.ApplicationStatus;
import com.overtime.system.entity.OvertimeApplication;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 加班单创建/更新请求。
 *
 * <p>注意：{@code hours} / {@code actualHours} 仅为兼容旧前端而保留，
 * 服务端一律重新计算，客户端传值会被忽略。
 */
@Data
public class OvertimeCreateRequest {

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String applicantName;

    @Size(max = 50, message = "长度不能超过 50 个字符")
    private String position;

    @NotNull(message = "不能为空")
    private LocalDate applyDate;

    private LocalDate overtimeDate;

    @NotNull(message = "不能为空")
    private OvertimeApplication.OvertimeType overtimeType;

    @NotBlank(message = "不能为空")
    private String startTime;

    @NotBlank(message = "不能为空")
    private String endTime;

    private Double hours;

    private Double actualHours;

    @NotBlank(message = "不能为空")
    @Size(max = 1000, message = "长度不能超过 1000 个字符")
    private String reason;

    /** 仅允许 DRAFT / PENDING，其余状态由审批流程驱动 */
    private ApplicationStatus status;
}
