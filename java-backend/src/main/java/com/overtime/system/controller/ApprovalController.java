package com.overtime.system.controller;

import com.overtime.system.common.ApiResponse;
import com.overtime.system.dto.ApprovalDTO;
import com.overtime.system.security.SecurityUtils;
import com.overtime.system.service.ApprovalService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 审批流水查询。
 *
 * <p>改造前这里还有一个 POST 接口可以直接写单据状态，构成第二条审批写路径且无状态校验，
 * 已移除；审批动作统一走 /api/overtime 与 /api/leave 下的 approve 接口。
 */
@RestController
@RequestMapping("/api/approval")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping("/application/{applicationId}")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<List<ApprovalDTO>> getApprovalsByApplication(@PathVariable Long applicationId,
                                                                    @RequestParam String applicationType) {
        return ApiResponse.ok(approvalService.listByApplication(applicationId, applicationType));
    }

    @GetMapping("/my")
    public ApiResponse<List<ApprovalDTO>> getMyApprovals() {
        return ApiResponse.ok(approvalService.listByApprover(SecurityUtils.currentEmployeeNo()));
    }
}
