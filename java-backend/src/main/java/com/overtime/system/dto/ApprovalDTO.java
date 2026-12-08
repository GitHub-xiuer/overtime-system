package com.overtime.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 审批流水响应。不直接暴露 Approval 实体，避免关联 User 的密码摘要随响应泄漏。
 */
@Data
public class ApprovalDTO {

    private Long id;
    private Long applicationId;
    private String applicationType;
    private String approverName;
    private String approverEmployeeNo;
    private java.time.LocalDateTime approveTime;
    private String result;
    private String comment;
    private String signatureData;
}
