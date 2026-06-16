package com.overtime.system.service;

import com.overtime.system.controller.LeaveController;
import com.overtime.system.dto.LeaveCreateRequest;
import com.overtime.system.dto.LeaveDTO;
import com.overtime.system.entity.LeaveApplication;
import com.overtime.system.entity.User;
import com.overtime.system.repository.LeaveApplicationRepository;
import com.overtime.system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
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

    // 根据开始时间、结束时间、开始日期、结束日期计算小时数
    private double calculateHours(LocalDate leaveDate, LocalDate leaveDateEnd, String startTime, String endTime) {
        if (startTime == null || endTime == null || leaveDate == null) return 0;
        try {
            String[] s = startTime.split(":");
            String[] e = endTime.split(":");
            int sh = Integer.parseInt(s[0].trim());
            int sm = Integer.parseInt(s[1].trim());
            int eh = Integer.parseInt(e[0].trim());
            int em = Integer.parseInt(e[1].trim());
            LocalDate endD = leaveDateEnd != null ? leaveDateEnd : leaveDate;
            long daysDiff = java.time.temporal.ChronoUnit.DAYS.between(leaveDate, endD) + 1;
            double partialHours = Math.ceil((eh * 60 + em - sh * 60 - sm) / 30.0) * 0.5;
            if (daysDiff > 1) {
                return (daysDiff - 1) * 8 + Math.max(partialHours, 0);
            }
            return Math.max(partialHours, 0);
        } catch (Exception ex) {
            return 0;
        }
    }

    @Transactional
    public LeaveDTO createLeave(LeaveCreateRequest request, String employeeNo) {
        User applicant = userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        LeaveApplication leave = new LeaveApplication();
        leave.setApplicant(applicant);
        leave.setApplicantName(request.getApplicantName() != null ? request.getApplicantName() : applicant.getName());
        leave.setContact(request.getContact());
        leave.setLeaveType(request.getLeaveType() != null ? request.getLeaveType() : "OVERTIME_COMPENSATE");
        leave.setLocation(request.getLocation() != null ? request.getLocation() : "广州");
        leave.setPosition(request.getPosition() != null ? request.getPosition() : applicant.getPosition());
        leave.setApplyDate(request.getApplyDate() != null ? request.getApplyDate() : LocalDate.now());
        leave.setLeaveDate(request.getLeaveDate() != null ? request.getLeaveDate() : leave.getApplyDate());
        leave.setLeaveDateEnd(request.getLeaveDateEnd() != null ? request.getLeaveDateEnd() : leave.getLeaveDate());
        leave.setStartTime(request.getStartTime());
        leave.setEndTime(request.getEndTime());
        leave.setReason(request.getReason());
        leave.setWorkAgent(request.getWorkAgent());
        leave.setPhone(request.getPhone());
        leave.setStatus(request.getStatus() != null ? request.getStatus() : "PENDING");

        // 核心修复：后端重新计算 hours/actualHours，避免前端传空
        double calculatedHours = calculateHours(leave.getLeaveDate(), leave.getLeaveDateEnd(), leave.getStartTime(), leave.getEndTime());
        if (request.getHours() != null && request.getHours() > 0) {
            leave.setHours(request.getHours());
        } else {
            leave.setHours(calculatedHours);
        }
        if (request.getActualHours() != null && request.getActualHours() > 0) {
            leave.setActualHours(request.getActualHours());
        } else {
            leave.setActualHours(calculatedHours);
        }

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
        if (request.getContact() != null) leave.setContact(request.getContact());
        if (request.getLeaveType() != null) leave.setLeaveType(request.getLeaveType());
        if (request.getLocation() != null) leave.setLocation(request.getLocation());
        if (request.getLeaveDateEnd() != null) leave.setLeaveDateEnd(request.getLeaveDateEnd());
        if (request.getWorkAgent() != null) leave.setWorkAgent(request.getWorkAgent());
        if (request.getPhone() != null) leave.setPhone(request.getPhone());
        if (request.getPosition() != null) leave.setPosition(request.getPosition());
        if (request.getApplyDate() != null) leave.setApplyDate(request.getApplyDate());
        if (request.getLeaveDate() != null) leave.setLeaveDate(request.getLeaveDate());
        if (request.getStartTime() != null) leave.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) leave.setEndTime(request.getEndTime());
        if (request.getReason() != null) leave.setReason(request.getReason());
        if (request.getStatus() != null) leave.setStatus(request.getStatus());

        // 更新时也要确保 hours/actualHours 有值
        double calculatedHours = calculateHours(leave.getLeaveDate(), leave.getLeaveDateEnd(), leave.getStartTime(), leave.getEndTime());
        if (request.getHours() != null && request.getHours() > 0) {
            leave.setHours(request.getHours());
        } else if (leave.getHours() == null) {
            leave.setHours(calculatedHours);
        }
        if (request.getActualHours() != null && request.getActualHours() > 0) {
            leave.setActualHours(request.getActualHours());
        } else if (leave.getActualHours() == null) {
            leave.setActualHours(calculatedHours);
        }

        leave = leaveRepository.save(leave);
        return convertToDTO(leave);
    }

    @Transactional
    public LeaveDTO approveLeave(Long id, LeaveController.ApproveRequest request) {
        LeaveApplication leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("调休申请不存在"));
        User approver = userRepository.findByEmployeeNo(request.getApproverEmployeeNo())
                .orElseThrow(() -> new RuntimeException("审批人不存在"));
        leave.setApprover(approver);
        leave.setApproverName(approver.getName());
        leave.setApproverEmployeeNo(approver.getEmployeeNo());
        leave.setApproveTime(java.time.LocalDateTime.now());
        leave.setStatus(request.getStatus() != null ? request.getStatus() : "APPROVED");
        if (request.getRemark() != null) leave.setRemark(request.getRemark());
        if (request.getSignatureData() != null) leave.setSignature(request.getSignatureData());
        leave = leaveRepository.save(leave);
        return convertToDTO(leave);
    }

    @Transactional
    public List<LeaveDTO> batchApprove(LeaveController.BatchApproveRequest request) {
        User approver = userRepository.findByEmployeeNo(request.getApproverEmployeeNo())
                .orElseThrow(() -> new RuntimeException("审批人不存在"));
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        List<LeaveApplication> leaves = leaveRepository.findAllById(request.getIds());
        for (LeaveApplication lv : leaves) {
            lv.setApprover(approver);
            lv.setApproverName(approver.getName());
            lv.setApproverEmployeeNo(approver.getEmployeeNo());
            lv.setApproveTime(now);
            lv.setStatus(request.getStatus() != null ? request.getStatus() : "APPROVED");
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
        dto.setName(leave.getApplicantName());
        dto.setContact(leave.getContact());
        dto.setLeaveType(leave.getLeaveType());
        dto.setLocation(leave.getLocation());
        dto.setLeaveDateEnd(leave.getLeaveDateEnd());
        dto.setWorkAgent(leave.getWorkAgent());
        dto.setPhone(leave.getPhone());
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