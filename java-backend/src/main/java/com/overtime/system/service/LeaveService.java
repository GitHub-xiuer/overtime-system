package com.overtime.system.service;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;
import com.overtime.system.dto.ApproveRequest;
import com.overtime.system.dto.BatchApproveRequest;
import com.overtime.system.dto.LeaveCreateRequest;
import com.overtime.system.dto.LeaveDTO;
import com.overtime.system.entity.ApplicationStatus;
import com.overtime.system.entity.LeaveApplication;
import com.overtime.system.entity.User;
import com.overtime.system.repository.LeaveApplicationRepository;
import com.overtime.system.security.SecurityUtils;
import com.overtime.system.util.TimeFormats;
import com.overtime.system.util.WorkHoursCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 调休单业务。
 *
 * <p>改造要点与 {@link OvertimeService} 一致：身份取自登录态、时长服务端重算、
 * 状态流转受状态机约束、禁止自审自批。
 */
@Service
public class LeaveService {

    private static final String APPLICATION_TYPE = "LEAVE";

    private static final String DEFAULT_LEAVE_TYPE = "OVERTIME_COMPENSATE";

    private final LeaveApplicationRepository leaveRepository;
    private final ApprovalService approvalService;

    public LeaveService(LeaveApplicationRepository leaveRepository, ApprovalService approvalService) {
        this.leaveRepository = leaveRepository;
        this.approvalService = approvalService;
    }

    @Transactional
    public LeaveDTO createLeave(LeaveCreateRequest request, User applicant) {
        ApplicationStatus targetStatus = resolveSubmitStatus(request.getStatus());

        LeaveApplication leave = new LeaveApplication();
        leave.setApplicant(applicant);
        leave.setApplicantName(defaultIfBlank(request.getApplicantName(), applicant.getName()));
        leave.setPosition(defaultIfBlank(request.getPosition(), applicant.getPosition()));
        leave.setContact(request.getContact());
        leave.setLeaveType(defaultIfBlank(request.getLeaveType(), DEFAULT_LEAVE_TYPE));
        leave.setLocation(request.getLocation());
        leave.setWorkAgent(request.getWorkAgent());
        leave.setPhone(request.getPhone());
        leave.setApplyDate(request.getApplyDate());
        leave.setLeaveDate(request.getLeaveDate());
        leave.setLeaveDateEnd(request.getLeaveDateEnd() != null ? request.getLeaveDateEnd() : request.getLeaveDate());
        leave.setStartTime(TimeFormats.normalizeHourMinute(request.getStartTime(), "开始时间"));
        leave.setEndTime(TimeFormats.normalizeHourMinute(request.getEndTime(), "结束时间"));
        leave.setReason(request.getReason());
        leave.setStatus(targetStatus);

        applyCalculatedHours(leave);
        return convertToDTO(leaveRepository.save(leave));
    }

    @Transactional(readOnly = true)
    public List<LeaveDTO> getMyLeaves(User applicant) {
        return leaveRepository.findByApplicantOrderByCreateTimeDesc(applicant)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LeaveDTO> getPendingLeaves() {
        return leaveRepository.findByStatusOrderByCreateTimeDesc(ApplicationStatus.PENDING)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LeaveDTO> getApprovedLeaves() {
        return leaveRepository.findByStatusOrderByApproveTimeDesc(ApplicationStatus.APPROVED)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LeaveDTO getLeaveById(Long id, User currentUser) {
        LeaveApplication leave = load(id);
        assertVisible(leave, currentUser);
        return convertToDTO(leave);
    }

    @Transactional
    public LeaveDTO updateLeave(Long id, LeaveCreateRequest request, User currentUser) {
        LeaveApplication leave = loadOwnDraft(id, currentUser);
        ApplicationStatus targetStatus = resolveSubmitStatus(request.getStatus());

        leave.setApplicantName(defaultIfBlank(request.getApplicantName(), leave.getApplicantName()));
        leave.setPosition(defaultIfBlank(request.getPosition(), leave.getPosition()));
        leave.setContact(request.getContact());
        leave.setLeaveType(defaultIfBlank(request.getLeaveType(), leave.getLeaveType()));
        leave.setLocation(request.getLocation());
        leave.setWorkAgent(request.getWorkAgent());
        leave.setPhone(request.getPhone());
        leave.setApplyDate(request.getApplyDate());
        leave.setLeaveDate(request.getLeaveDate());
        leave.setLeaveDateEnd(request.getLeaveDateEnd() != null ? request.getLeaveDateEnd() : request.getLeaveDate());
        leave.setStartTime(TimeFormats.normalizeHourMinute(request.getStartTime(), "开始时间"));
        leave.setEndTime(TimeFormats.normalizeHourMinute(request.getEndTime(), "结束时间"));
        leave.setReason(request.getReason());
        leave.setStatus(leave.getStatus().transitTo(targetStatus));

        applyCalculatedHours(leave);
        return convertToDTO(leaveRepository.save(leave));
    }

    @Transactional
    public LeaveDTO approveLeave(Long id, ApproveRequest request, User approver) {
        ApplicationStatus decision = validateDecision(request.getStatus());
        LeaveApplication leave = load(id);

        leave.setStatus(leave.getStatus().transitTo(decision));
        assertNotSelfApproval(leave.getApplicant(), approver);

        leave.setApprover(approver);
        leave.setApproverName(approver.getName());
        leave.setApproverEmployeeNo(approver.getEmployeeNo());
        leave.setApproveTime(LocalDateTime.now());
        if (request.getRemark() != null) {
            leave.setRemark(request.getRemark());
        }
        if (request.getSignatureData() != null) {
            leave.setSignature(request.getSignatureData());
        }

        LeaveApplication saved = leaveRepository.save(leave);
        approvalService.record(saved.getId(), APPLICATION_TYPE, approver, decision,
                request.getRemark(), request.getSignatureData());
        return convertToDTO(saved);
    }

    @Transactional
    public List<LeaveDTO> batchApprove(BatchApproveRequest request, User approver) {
        ApplicationStatus decision = validateDecision(request.getStatus());
        List<LeaveApplication> leaves = leaveRepository.findAllById(request.getIds());

        if (leaves.size() != request.getIds().stream().distinct().count()) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND, "存在已删除的申请单，请刷新后重试");
        }

        for (LeaveApplication leave : leaves) {
            leave.getStatus().transitTo(decision);
            assertNotSelfApproval(leave.getApplicant(), approver);
        }

        LocalDateTime now = LocalDateTime.now();
        for (LeaveApplication leave : leaves) {
            leave.setApprover(approver);
            leave.setApproverName(approver.getName());
            leave.setApproverEmployeeNo(approver.getEmployeeNo());
            leave.setApproveTime(now);
            leave.setStatus(decision);
            if (request.getRemark() != null) {
                leave.setRemark(request.getRemark());
            }
            if (request.getSignatureData() != null) {
                leave.setSignature(request.getSignatureData());
            }
        }
        leaveRepository.saveAll(leaves);

        for (LeaveApplication leave : leaves) {
            approvalService.record(leave.getId(), APPLICATION_TYPE, approver, decision,
                    request.getRemark(), request.getSignatureData());
        }
        return leaves.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /** 服务端统一重算 hours / actualHours，忽略客户端传值。 */
    private void applyCalculatedHours(LeaveApplication leave) {
        double hours = WorkHoursCalculator.leaveHours(leave.getLeaveDate(), leave.getLeaveDateEnd(),
                leave.getStartTime(), leave.getEndTime());
        leave.setHours(hours);
        leave.setActualHours(hours);
    }

    private LeaveApplication load(Long id) {
        return leaveRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
    }

    private LeaveApplication loadOwnDraft(Long id, User currentUser) {
        LeaveApplication leave = load(id);
        if (!Objects.equals(leave.getApplicant().getId(), currentUser.getId())) {
            throw new BusinessException(ErrorCode.APPLICANT_ONLY);
        }
        if (leave.getStatus() != ApplicationStatus.DRAFT) {
            throw new BusinessException(ErrorCode.STATUS_TRANSITION_DENIED, "只有草稿状态的申请可以修改");
        }
        return leave;
    }

    private void assertVisible(LeaveApplication leave, User currentUser) {
        boolean isOwner = Objects.equals(leave.getApplicant().getId(), currentUser.getId());
        if (!isOwner && !SecurityUtils.isManagement(currentUser)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    private ApplicationStatus validateDecision(ApplicationStatus decision) {
        if (decision != ApplicationStatus.APPROVED && decision != ApplicationStatus.REJECTED) {
            throw new BusinessException(ErrorCode.STATUS_TRANSITION_DENIED, "审批结论只能是通过或驳回");
        }
        return decision;
    }

    private ApplicationStatus resolveSubmitStatus(ApplicationStatus requested) {
        ApplicationStatus target = requested == null ? ApplicationStatus.PENDING : requested;
        if (!ApplicationStatus.isSubmittable(target)) {
            throw new BusinessException(ErrorCode.STATUS_TRANSITION_DENIED, "提交时只能保存为草稿或提交审批");
        }
        return target;
    }

    private void assertNotSelfApproval(User applicant, User approver) {
        if (applicant != null && Objects.equals(applicant.getId(), approver.getId())) {
            throw new BusinessException(ErrorCode.APPROVER_NOT_ALLOWED, "不能审批自己提交的申请");
        }
    }

    private static String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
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
        dto.setStatus(leave.getStatus() != null ? leave.getStatus().name() : null);
        dto.setApproverName(leave.getApproverName());
        dto.setApproverEmployeeNo(leave.getApproverEmployeeNo());
        dto.setApproveTime(leave.getApproveTime());
        dto.setRemark(leave.getRemark());
        dto.setSignature(leave.getSignature());
        dto.setCreateTime(leave.getCreateTime());
        return dto;
    }
}
