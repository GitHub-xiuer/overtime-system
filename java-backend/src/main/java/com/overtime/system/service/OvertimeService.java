package com.overtime.system.service;

import com.overtime.system.dto.OvertimeCreateRequest;
import com.overtime.system.dto.OvertimeDTO;
import com.overtime.system.entity.OvertimeApplication;
import com.overtime.system.entity.User;
import com.overtime.system.repository.OvertimeApplicationRepository;
import com.overtime.system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OvertimeService {

    private final OvertimeApplicationRepository overtimeRepository;
    private final UserRepository userRepository;

    public OvertimeService(OvertimeApplicationRepository overtimeRepository, UserRepository userRepository) {
        this.overtimeRepository = overtimeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OvertimeDTO createOvertime(OvertimeCreateRequest request, String employeeNo) {
        User applicant = userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        OvertimeApplication overtime = new OvertimeApplication();
        overtime.setApplicant(applicant);
        overtime.setApplicantName(request.getApplicantName() != null ? request.getApplicantName() : applicant.getName());
        overtime.setPosition(request.getPosition() != null ? request.getPosition() : applicant.getPosition());
        overtime.setApplyDate(request.getApplyDate());
        overtime.setOvertimeDate(request.getOvertimeDate() != null ? request.getOvertimeDate() : request.getApplyDate());
        if (request.getOvertimeType() != null) {
            overtime.setOvertimeType(OvertimeApplication.OvertimeType.valueOf(request.getOvertimeType()));
        }
        overtime.setStartTime(request.getStartTime());
        overtime.setEndTime(request.getEndTime());
        overtime.setHours(request.getHours());
        overtime.setActualHours(request.getActualHours());
        overtime.setReason(request.getReason());
        overtime.setStatus(request.getStatus() != null ? request.getStatus() : "PENDING");

        overtime = overtimeRepository.save(overtime);
        return convertToDTO(overtime);
    }

    public List<OvertimeDTO> getMyOvertimes(String employeeNo) {
        User applicant = userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        return overtimeRepository.findByApplicantOrderByCreateTimeDesc(applicant)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OvertimeDTO> getPendingOvertimes() {
        return overtimeRepository.findByStatusOrderByCreateTimeDesc("PENDING")
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OvertimeDTO> getApprovedOvertimes() {
        return overtimeRepository.findByStatusOrderByApproveTimeDesc("APPROVED")
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public OvertimeDTO getOvertimeById(Long id) {
        OvertimeApplication overtime = overtimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("加班申请不存在"));
        return convertToDTO(overtime);
    }

    @Transactional
    public OvertimeDTO updateOvertimeStatus(Long id, String status) {
        OvertimeApplication overtime = overtimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("加班申请不存在"));

        overtime.setStatus(status);
        overtime = overtimeRepository.save(overtime);
        return convertToDTO(overtime);
    }

    @Transactional
    public OvertimeDTO updateOvertime(Long id, OvertimeCreateRequest request) {
        OvertimeApplication overtime = overtimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("加班申请不存在"));

        if (request.getApplicantName() != null) {
            overtime.setApplicantName(request.getApplicantName());
        }
        if (request.getPosition() != null) {
            overtime.setPosition(request.getPosition());
        }
        if (request.getApplyDate() != null) {
            overtime.setApplyDate(request.getApplyDate());
        }
        if (request.getOvertimeDate() != null) {
            overtime.setOvertimeDate(request.getOvertimeDate());
        }
        if (request.getOvertimeType() != null) {
            overtime.setOvertimeType(OvertimeApplication.OvertimeType.valueOf(request.getOvertimeType()));
        }
        if (request.getStartTime() != null) {
            overtime.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            overtime.setEndTime(request.getEndTime());
        }
        if (request.getHours() != null) {
            overtime.setHours(request.getHours());
        }
        if (request.getActualHours() != null) {
            overtime.setActualHours(request.getActualHours());
        }
        if (request.getReason() != null) {
            overtime.setReason(request.getReason());
        }
        if (request.getStatus() != null) {
            overtime.setStatus(request.getStatus());
        }

        overtime = overtimeRepository.save(overtime);
        return convertToDTO(overtime);
    }

    @Transactional
    public OvertimeDTO approveOvertime(Long id, com.overtime.system.controller.OvertimeController.ApproveRequest request) {
        OvertimeApplication overtime = overtimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("加班申请不存在"));

        User approver = userRepository.findByEmployeeNo(request.getApproverEmployeeNo())
                .orElseThrow(() -> new RuntimeException("审批人不存在"));

        overtime.setApprover(approver);
        overtime.setApproveTime(java.time.LocalDateTime.now());
        overtime.setStatus("APPROVED");
        if (request.getRemark() != null) {
            overtime.setRemark(request.getRemark());
        }
        if (request.getSignatureData() != null) {
            overtime.setSignature(request.getSignatureData());
        }

        overtime = overtimeRepository.save(overtime);
        return convertToDTO(overtime);
    }

    @Transactional
    public List<OvertimeDTO> batchApprove(com.overtime.system.controller.OvertimeController.BatchApproveRequest request) {
        User approver = userRepository.findByEmployeeNo(request.getApproverEmployeeNo())
                .orElseThrow(() -> new RuntimeException("审批人不存在"));

        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        List<OvertimeApplication> overtimes = overtimeRepository.findAllById(request.getIds());
        for (OvertimeApplication ot : overtimes) {
            ot.setApprover(approver);
            ot.setApproveTime(now);
            ot.setStatus("APPROVED");
            if (request.getRemark() != null) {
                ot.setRemark(request.getRemark());
            }
            if (request.getSignatureData() != null) {
                ot.setSignature(request.getSignatureData());
            }
        }
        overtimeRepository.saveAll(overtimes);
        return overtimes.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private OvertimeDTO convertToDTO(OvertimeApplication overtime) {
        OvertimeDTO dto = new OvertimeDTO();
        dto.setId(overtime.getId());
        dto.setApplicantName(overtime.getApplicantName());
        dto.setPosition(overtime.getPosition());
        dto.setApplyDate(overtime.getApplyDate());
        dto.setOvertimeType(overtime.getOvertimeType() != null ? overtime.getOvertimeType().name() : null);
        if (overtime.getApplicant() != null) {
            dto.setApplicantEmployeeNo(overtime.getApplicant().getEmployeeNo());
            dto.setDepartment(overtime.getApplicant().getDepartment());
        }
        dto.setOvertimeDate(overtime.getOvertimeDate());
        dto.setStartTime(overtime.getStartTime());
        dto.setEndTime(overtime.getEndTime());
        dto.setHours(overtime.getHours());
        dto.setActualHours(overtime.getActualHours());
        dto.setReason(overtime.getReason());
        dto.setStatus(overtime.getStatus());
        if (overtime.getApprover() != null) {
            dto.setApproverName(overtime.getApprover().getName());
            dto.setApproverEmployeeNo(overtime.getApprover().getEmployeeNo());
        }
        dto.setApproveTime(overtime.getApproveTime());
        dto.setRemark(overtime.getRemark());
        dto.setSignature(overtime.getSignature());
        dto.setCreateTime(overtime.getCreateTime());
        return dto;
    }
}
