package com.overtime.system.controller;

import com.overtime.system.dto.OvertimeCreateRequest;
import com.overtime.system.dto.OvertimeDTO;
import com.overtime.system.service.OvertimeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/overtime")
public class OvertimeController {

    private final OvertimeService overtimeService;

    public OvertimeController(OvertimeService overtimeService) {
        this.overtimeService = overtimeService;
    }

    @GetMapping("/test")
    public String test() {
        return "OvertimeController is working!";
    }

    @PostMapping
    public ResponseEntity<OvertimeDTO> createOvertime(@RequestBody OvertimeCreateRequest request,
                                                       @RequestHeader(value = "X-Employee-No", required = false) String employeeNo) {
        if (employeeNo == null) {
            employeeNo = "EMP001";
        }
        OvertimeDTO dto = overtimeService.createOvertime(request, employeeNo);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/my")
    public ResponseEntity<List<OvertimeDTO>> getMyOvertimes(@RequestHeader(value = "X-Employee-No", required = false) String employeeNo) {
        if (employeeNo == null) {
            employeeNo = "EMP001";
        }
        List<OvertimeDTO> list = overtimeService.getMyOvertimes(employeeNo);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<OvertimeDTO>> getPendingOvertimes() {
        List<OvertimeDTO> list = overtimeService.getPendingOvertimes();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/approved")
    public ResponseEntity<List<OvertimeDTO>> getApprovedOvertimes() {
        List<OvertimeDTO> list = overtimeService.getApprovedOvertimes();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OvertimeDTO> getOvertimeById(@PathVariable Long id) {
        OvertimeDTO dto = overtimeService.getOvertimeById(id);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OvertimeDTO> updateOvertimeStatus(@PathVariable Long id,
                                                             @RequestParam String status) {
        OvertimeDTO dto = overtimeService.updateOvertimeStatus(id, status);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OvertimeDTO> updateOvertime(@PathVariable Long id,
                                                      @RequestBody OvertimeCreateRequest request) {
        OvertimeDTO dto = overtimeService.updateOvertime(id, request);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<OvertimeDTO> approveOvertime(@PathVariable Long id,
                                                        @RequestBody ApproveRequest request) {
        OvertimeDTO dto = overtimeService.approveOvertime(id, request);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/batch-approve")
    public ResponseEntity<List<OvertimeDTO>> batchApproveOvertime(@RequestBody BatchApproveRequest request) {
        List<OvertimeDTO> list = overtimeService.batchApprove(request);
        return ResponseEntity.ok(list);
    }

    public static class ApproveRequest {
        private String approverEmployeeNo;
        private String signatureData;
        private String remark;

        public String getApproverEmployeeNo() { return approverEmployeeNo; }
        public void setApproverEmployeeNo(String approverEmployeeNo) { this.approverEmployeeNo = approverEmployeeNo; }
        public String getSignatureData() { return signatureData; }
        public void setSignatureData(String signatureData) { this.signatureData = signatureData; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
    }

    public static class BatchApproveRequest {
        private List<Long> ids;
        private String approverEmployeeNo;
        private String signatureData;
        private String remark;

        public List<Long> getIds() { return ids; }
        public void setIds(List<Long> ids) { this.ids = ids; }
        public String getApproverEmployeeNo() { return approverEmployeeNo; }
        public void setApproverEmployeeNo(String approverEmployeeNo) { this.approverEmployeeNo = approverEmployeeNo; }
        public String getSignatureData() { return signatureData; }
        public void setSignatureData(String signatureData) { this.signatureData = signatureData; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
    }
}
