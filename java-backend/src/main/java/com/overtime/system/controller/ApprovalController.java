package com.overtime.system.controller;

import com.overtime.system.entity.Approval;
import com.overtime.system.service.ApprovalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approval")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @PostMapping
    public ResponseEntity<Approval> approve(@RequestParam Long applicationId,
                                             @RequestParam String applicationType,
                                             @RequestParam String result,
                                             @RequestParam(required = false) String comment,
                                             @RequestParam(required = false) String signatureData,
                                             @RequestHeader("X-Employee-No") String approverEmployeeNo) {
        Approval approval = approvalService.approve(applicationId, applicationType, approverEmployeeNo,
                result, comment, signatureData);
        return ResponseEntity.ok(approval);
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<List<Approval>> getApprovalsByApplication(@PathVariable Long applicationId,
                                                                      @RequestParam String applicationType) {
        List<Approval> list = approvalService.getApprovalsByApplication(applicationId, applicationType);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/my")
    public ResponseEntity<List<Approval>> getMyApprovals(@RequestHeader("X-Employee-No") String approverEmployeeNo) {
        List<Approval> list = approvalService.getApprovalsByApprover(approverEmployeeNo);
        return ResponseEntity.ok(list);
    }
}
