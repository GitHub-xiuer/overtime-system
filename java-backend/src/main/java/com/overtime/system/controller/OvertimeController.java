package com.overtime.system.controller;

import com.overtime.system.common.ApiResponse;
import com.overtime.system.dto.ApproveRequest;
import com.overtime.system.dto.BatchApproveRequest;
import com.overtime.system.dto.OvertimeCreateRequest;
import com.overtime.system.dto.OvertimeDTO;
import com.overtime.system.security.SecurityUtils;
import com.overtime.system.service.OvertimeService;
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
@RequestMapping("/api/overtime")
public class OvertimeController {

    private final OvertimeService overtimeService;

    public OvertimeController(OvertimeService overtimeService) {
        this.overtimeService = overtimeService;
    }

    @PostMapping
    public ApiResponse<OvertimeDTO> createOvertime(@Valid @RequestBody OvertimeCreateRequest request) {
        return ApiResponse.ok(overtimeService.createOvertime(request, SecurityUtils.currentUser()));
    }

    @GetMapping("/my")
    public ApiResponse<List<OvertimeDTO>> getMyOvertimes() {
        return ApiResponse.ok(overtimeService.getMyOvertimes(SecurityUtils.currentUser()));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<List<OvertimeDTO>> getPendingOvertimes() {
        return ApiResponse.ok(overtimeService.getPendingOvertimes());
    }

    @GetMapping("/approved")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<List<OvertimeDTO>> getApprovedOvertimes() {
        return ApiResponse.ok(overtimeService.getApprovedOvertimes());
    }

    @GetMapping("/{id}")
    public ApiResponse<OvertimeDTO> getOvertimeById(@PathVariable Long id) {
        return ApiResponse.ok(overtimeService.getOvertimeById(id, SecurityUtils.currentUser()));
    }

    @PutMapping("/{id}")
    public ApiResponse<OvertimeDTO> updateOvertime(@PathVariable Long id,
                                                   @Valid @RequestBody OvertimeCreateRequest request) {
        return ApiResponse.ok(overtimeService.updateOvertime(id, request, SecurityUtils.currentUser()));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<OvertimeDTO> approveOvertime(@PathVariable Long id,
                                                    @Valid @RequestBody ApproveRequest request) {
        return ApiResponse.ok(overtimeService.approveOvertime(id, request, SecurityUtils.currentUser()));
    }

    @PostMapping("/batch-approve")
    @PreAuthorize("hasAnyRole('LEADER','HR','ADMIN')")
    public ApiResponse<List<OvertimeDTO>> batchApproveOvertime(@Valid @RequestBody BatchApproveRequest request) {
        return ApiResponse.ok(overtimeService.batchApprove(request, SecurityUtils.currentUser()));
    }
}
