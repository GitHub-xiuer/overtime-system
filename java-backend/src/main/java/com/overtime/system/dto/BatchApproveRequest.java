package com.overtime.system.dto;

import com.overtime.system.entity.ApplicationStatus;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 批量审批请求。
 */
@Data
public class BatchApproveRequest {

    @NotEmpty(message = "不能为空")
    @Size(max = 100, message = "单次最多审批 100 条")
    private List<@NotNull Long> ids;

    @NotNull(message = "不能为空")
    private ApplicationStatus status;

    @Size(max = 500, message = "长度不能超过 500 个字符")
    private String remark;

    private String signatureData;
}
