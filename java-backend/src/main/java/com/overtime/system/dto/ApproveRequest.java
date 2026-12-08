package com.overtime.system.dto;

import com.overtime.system.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 单条审批请求。审批人身份由登录态决定，不再从请求体读取员工号。
 */
@Data
public class ApproveRequest {

    @NotNull(message = "不能为空")
    private ApplicationStatus status;

    @Size(max = 500, message = "长度不能超过 500 个字符")
    private String remark;

    /** 审批签名图（base64），非必填 */
    private String signatureData;
}
