package com.overtime.system.controller;

import com.overtime.system.common.ApiResponse;
import com.overtime.system.dto.ApproveRequest;
import com.overtime.system.dto.BatchApproveRequest;
import com.overtime.system.dto.LeaveCreateRequest;
import com.overtime.system.dto.LeaveDTO;
import com.overtime.system.security.SecurityUtils;
import com.overtime.system.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    public ApiResponse<LeaveDTO> createLeave(@Valid @RequestBody LeaveCreateRequest request) {
        return ApiResponse.ok(leaveService.createLeave(request, SecurityUtils.currentUser()));
    }

    @GetMapping("/my")
    public ApiResponse<List<LeaveDTO>> getMyLeaves() {
        return ApiResponse.ok(leaveService.getMyLeaves(SecurityUtils.currentUser()));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<List<LeaveDTO>> getPendingLeaves() {
        return ApiResponse.ok(leaveService.getPendingLeaves());
    }

    @GetMapping("/approved")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<List<LeaveDTO>> getApprovedLeaves() {
        return ApiResponse.ok(leaveService.getApprovedLeaves());
    }

    @GetMapping("/{id}")
    public ApiResponse<LeaveDTO> getLeaveById(@PathVariable Long id) {
        return ApiResponse.ok(leaveService.getLeaveById(id, SecurityUtils.currentUser()));
    }

    @PutMapping("/{id}")
    public ApiResponse<LeaveDTO> updateLeave(@PathVariable Long id,
                                             @Valid @RequestBody LeaveCreateRequest request) {
        return ApiResponse.ok(leaveService.updateLeave(id, request, SecurityUtils.currentUser()));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<LeaveDTO> approveLeave(@PathVariable Long id,
                                              @Valid @RequestBody ApproveRequest request) {
        return ApiResponse.ok(leaveService.approveLeave(id, request, SecurityUtils.currentUser()));
    }

    @PostMapping("/batch-approve")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<List<LeaveDTO>> batchApproveLeaves(@Valid @RequestBody BatchApproveRequest request) {
        return ApiResponse.ok(leaveService.batchApprove(request, SecurityUtils.currentUser()));
    }
}
