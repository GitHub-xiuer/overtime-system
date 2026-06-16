package com.overtime.system.controller;

import com.overtime.system.dto.LeaveCreateRequest;
import com.overtime.system.dto.LeaveDTO;
import com.overtime.system.service.LeaveService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    public ResponseEntity<LeaveDTO> createLeave(@RequestBody LeaveCreateRequest request,
                                                @RequestHeader(value = "X-Employee-No", required = false) String employeeNo) {
        if (employeeNo == null) employeeNo = "EMP001";
        LeaveDTO dto = leaveService.createLeave(request, employeeNo);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/my")
    public ResponseEntity<List<LeaveDTO>> getMyLeaves(@RequestHeader(value = "X-Employee-No", required = false) String employeeNo) {
        if (employeeNo == null) employeeNo = "EMP001";
        List<LeaveDTO> list = leaveService.getMyLeaves(employeeNo);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LeaveDTO>> getPendingLeaves() {
        List<LeaveDTO> list = leaveService.getPendingLeaves();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/approved")
    public ResponseEntity<List<LeaveDTO>> getApprovedLeaves() {
        List<LeaveDTO> list = leaveService.getApprovedLeaves();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaveDTO> getLeaveById(@PathVariable Long id) {
        LeaveDTO dto = leaveService.getLeaveById(id);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeaveDTO> updateLeave(@PathVariable Long id,
                                                @RequestBody LeaveCreateRequest request) {
        LeaveDTO dto = leaveService.updateLeave(id, request);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<LeaveDTO> approveLeave(@PathVariable Long id,
                                                 @RequestBody ApproveRequest request) {
        LeaveDTO dto = leaveService.approveLeave(id, request);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/batch-approve")
    public ResponseEntity<List<LeaveDTO>> batchApproveLeaves(@RequestBody BatchApproveRequest request) {
        List<LeaveDTO> list = leaveService.batchApprove(request);
        return ResponseEntity.ok(list);
    }

    public static class ApproveRequest {
        private String approverEmployeeNo;
        private String signatureData;
        private String remark;
        private String status;

        public String getApproverEmployeeNo() { return approverEmployeeNo; }
        public void setApproverEmployeeNo(String v) { this.approverEmployeeNo = v; }
        public String getSignatureData() { return signatureData; }
        public void setSignatureData(String v) { this.signatureData = v; }
        public String getRemark() { return remark; }
        public void setRemark(String v) { this.remark = v; }
        public String getStatus() { return status; }
        public void setStatus(String v) { this.status = v; }
    }

    public static class BatchApproveRequest {
        private List<Long> ids;
        private String approverEmployeeNo;
        private String signatureData;
        private String remark;
        private String status;

        public List<Long> getIds() { return ids; }
        public void setIds(List<Long> v) { this.ids = v; }
        public String getApproverEmployeeNo() { return approverEmployeeNo; }
        public void setApproverEmployeeNo(String v) { this.approverEmployeeNo = v; }
        public String getSignatureData() { return signatureData; }
        public void setSignatureData(String v) { this.signatureData = v; }
        public String getRemark() { return remark; }
        public void setRemark(String v) { this.remark = v; }
        public String getStatus() { return status; }
        public void setStatus(String v) { this.status = v; }
    }
}