package com.overtime.system.service;

import com.overtime.system.dto.LeaveCreateRequest;
import com.overtime.system.dto.LeaveDTO;
import com.overtime.system.entity.LeaveApplication;
import com.overtime.system.entity.User;
import com.overtime.system.repository.LeaveApplicationRepository;
import com.overtime.system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveService {

    private final LeaveApplicationRepository leaveRepository;
    private final UserRepository userRepository;

    public LeaveService(LeaveApplicationRepository leaveRepository, UserRepository userRepository) {
        this.leaveRepository = leaveRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public LeaveDTO createLeave(LeaveCreateRequest request, String employeeNo) {
        User applicant = userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        LeaveApplication leave = new LeaveApplication();
        leave.setApplicant(applicant);
        leave.setApplicantName(request.getApplicantName() != null ? request.getApplicantName() : applicant.getName());
        leave.setPosition(request.getPosition() != null ? request.getPosition() : applicant.getPosition());
        leave.setApplyDate(request.getApplyDate() != null ? request.getApplyDate() : java.time.LocalDate.now());
        leave.setLeaveDate(request.getLeaveDate() != null ? request.getLeaveDate() : request.getApplyDate());
        leave.setStartTime(request.getStartTime());
        leave.setEndTime(request.getEndTime());
        leave.setHours(request.getHours());
        leave.setActualHours(request.getActualHours());
        leave.setReason(request.getReason());
        leave.setStatus(request.getStatus() != null ? request.getStatus() : "PENDING");

        leave = leaveRepository.save(leave);
        return convertToDTO(leave);
    }

    public List<LeaveDTO> getMyLeaves(String employeeNo) {
        User applicant = userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return leaveRepository.findByApplicantOrderByCreateTimeDesc(applicant)
                .stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public List<LeaveDTO> getPendingLeaves() {
        return leaveRepository.findByStatusOrderByCreateTimeDesc("PENDING")
                .stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public List<LeaveDTO> getApprovedLeaves() {
        return leaveRepository.findByStatusOrderByApproveTimeDesc("APPROVED")
                .stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public LeaveDTO getLeaveById(Long id) {
        LeaveApplication leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("调休申请不存在"));
        return convertToDTO(leave);
    }

    @Transactional
    public LeaveDTO updateLeave(Long id, LeaveCreateRequest request) {
        LeaveApplication leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("调休申请不存在"));
        if (request.getApplicantName() != null) leave.setApplicantName(request.getApplicantName());
        if (request.getPosition() != null) leave.setPosition(request.getPosition());
        if (request.getApplyDate() != null) leave.setApplyDate(request.getApplyDate());
        if (request.getLeaveDate() != null) leave.setLeaveDate(request.getLeaveDate());
        if (request.getStartTime() != null) leave.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) leave.setEndTime(request.getEndTime());
        if (request.getHours() != null) leave.setHours(request.getHours());
        if (request.getActualHours() != null) leave.setActualHours(request.getActualHours());
        if (request.getReason() != null) leave.setReason(request.getReason());
        if (request.getStatus() != null) leave.setStatus(request.getStatus());
        leave = leaveRepository.save(leave);
        return convertToDTO(leave);
    }

    @Transactional
    public LeaveDTO approveLeave(Long id, com.overtime.system.controller.LeaveController.ApproveRequest request) {
        LeaveApplication leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("调休申请不存在"));
        User approver = userRepository.findByEmployeeNo(request.getApproverEmployeeNo())
                .orElseThrow(() -> new RuntimeException("审批人不存在"));
        leave.setApprover(approver);
        leave.setApproverName(approver.getName());
        leave.setApproverEmployeeNo(approver.getEmployeeNo());
        leave.setApproveTime(java.time.LocalDateTime.now());
        leave.setStatus("APPROVED");
        if (request.getRemark() != null) leave.setRemark(request.getRemark());
        if (request.getSignatureData() != null) leave.setSignature(request.getSignatureData());
        leave = leaveRepository.save(leave);
        return convertToDTO(leave);
    }

    @Transactional
    public List<LeaveDTO> batchApprove(com.overtime.system.controller.LeaveController.BatchApproveRequest request) {
        User approver = userRepository.findByEmployeeNo(request.getApproverEmployeeNo())
                .orElseThrow(() -> new RuntimeException("审批人不存在"));
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        List<LeaveApplication> leaves = leaveRepository.findAllById(request.getIds());
        for (LeaveApplication lv : leaves) {
            lv.setApprover(approver);
            lv.setApproverName(approver.getName());
            lv.setApproverEmployeeNo(approver.getEmployeeNo());
            lv.setApproveTime(now);
            lv.setStatus("APPROVED");
            if (request.getRemark() != null) lv.setRemark(request.getRemark());
            if (request.getSignatureData() != null) lv.setSignature(request.getSignatureData());
        }
        leaveRepository.saveAll(leaves);
        return leaves.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private LeaveDTO convertToDTO(LeaveApplication leave) {
        LeaveDTO dto = new LeaveDTO();
        dto.setId(leave.getId());
        if (leave.getApplicant() != null) {
            dto.setApplicantEmployeeNo(leave.getApplicant().getEmployeeNo());
            dto.setDepartment(leave.getApplicant().getDepartment());
        }
        dto.setApplicantName(leave.getApplicantName());
        dto.setPosition(leave.getPosition());
        dto.setApplyDate(leave.getApplyDate());
        dto.setLeaveDate(leave.getLeaveDate());
        dto.setStartTime(leave.getStartTime());
        dto.setEndTime(leave.getEndTime());
        dto.setHours(leave.getHours());
        dto.setActualHours(leave.getActualHours());
        dto.setReason(leave.getReason());
        dto.setStatus(leave.getStatus());
        dto.setApproverName(leave.getApproverName());
        dto.setApproverEmployeeNo(leave.getApproverEmployeeNo());
        dto.setApproveTime(leave.getApproveTime());
        dto.setRemark(leave.getRemark());
        dto.setSignature(leave.getSignature());
        dto.setCreateTime(leave.getCreateTime());
        return dto;
    }
}