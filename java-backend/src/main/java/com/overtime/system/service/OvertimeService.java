package com.overtime.system.service;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;
import com.overtime.system.dto.ApproveRequest;
import com.overtime.system.dto.BatchApproveRequest;
import com.overtime.system.dto.OvertimeCreateRequest;
import com.overtime.system.dto.OvertimeDTO;
import com.overtime.system.entity.ApplicationStatus;
import com.overtime.system.entity.OvertimeApplication;
import com.overtime.system.entity.User;
import com.overtime.system.repository.OvertimeApplicationRepository;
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
 * 加班单业务。
 *
 * <p>改造要点：
 * <ul>
 *   <li>申请人来自登录态，不再读取客户端自报的 X-Employee-No；</li>
 *   <li>加班时长由服务端按起止时间重算，客户端传值被忽略；</li>
 *   <li>状态流转走 {@link ApplicationStatus} 校验，禁止客户端直接置为已通过；</li>
 *   <li>审批人不得为自己提交的单据。</li>
 * </ul>
 */
@Service
public class OvertimeService {

    private static final String APPLICATION_TYPE = "OVERTIME";

    private final OvertimeApplicationRepository overtimeRepository;
    private final ApprovalService approvalService;

    public OvertimeService(OvertimeApplicationRepository overtimeRepository, ApprovalService approvalService) {
        this.overtimeRepository = overtimeRepository;
        this.approvalService = approvalService;
    }

    @Transactional
    public OvertimeDTO createOvertime(OvertimeCreateRequest request, User applicant) {
        ApplicationStatus targetStatus = resolveSubmitStatus(request.getStatus());

        LocalDateTime start = TimeFormats.parseDateTime(request.getStartTime(), request.getOvertimeDate(), "开始时间");
        LocalDateTime end = TimeFormats.parseDateTime(request.getEndTime(), request.getOvertimeDate(), "结束时间");
        double hours = WorkHoursCalculator.overtimeHours(start, end);

        OvertimeApplication overtime = new OvertimeApplication();
        overtime.setApplicant(applicant);
        overtime.setApplicantName(defaultIfBlank(request.getApplicantName(), applicant.getName()));
        overtime.setPosition(defaultIfBlank(request.getPosition(), applicant.getPosition()));
        overtime.setApplyDate(request.getApplyDate());
        // 加班归属日期以开始时间的日期为准，避免与申请日期混淆
        overtime.setOvertimeDate(start.toLocalDate());
        overtime.setOvertimeType(request.getOvertimeType());
        overtime.setStartTime(TimeFormats.formatDateTime(start));
        overtime.setEndTime(TimeFormats.formatDateTime(end));
        overtime.setHours(hours);
        overtime.setActualHours(hours);
        overtime.setReason(request.getReason());
        overtime.setStatus(targetStatus);

        return convertToDTO(overtimeRepository.save(overtime));
    }

    @Transactional(readOnly = true)
    public List<OvertimeDTO> getMyOvertimes(User applicant) {
        return overtimeRepository.findByApplicantOrderByCreateTimeDesc(applicant)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OvertimeDTO> getPendingOvertimes() {
        return overtimeRepository.findByStatusOrderByCreateTimeDesc(ApplicationStatus.PENDING)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OvertimeDTO> getApprovedOvertimes() {
        return overtimeRepository.findByStatusOrderByApproveTimeDesc(ApplicationStatus.APPROVED)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OvertimeDTO getOvertimeById(Long id, User currentUser) {
        OvertimeApplication overtime = load(id);
        assertVisible(overtime, currentUser);
        return convertToDTO(overtime);
    }

    @Transactional
    public OvertimeDTO updateOvertime(Long id, OvertimeCreateRequest request, User currentUser) {
        OvertimeApplication overtime = loadOwnDraft(id, currentUser);
        ApplicationStatus targetStatus = resolveSubmitStatus(request.getStatus());

        LocalDateTime start = TimeFormats.parseDateTime(request.getStartTime(),
                request.getOvertimeDate() != null ? request.getOvertimeDate() : overtime.getOvertimeDate(), "开始时间");
        LocalDateTime end = TimeFormats.parseDateTime(request.getEndTime(),
                request.getOvertimeDate() != null ? request.getOvertimeDate() : overtime.getOvertimeDate(), "结束时间");
        double hours = WorkHoursCalculator.overtimeHours(start, end);

        overtime.setApplicantName(defaultIfBlank(request.getApplicantName(), overtime.getApplicantName()));
        overtime.setPosition(defaultIfBlank(request.getPosition(), overtime.getPosition()));
        overtime.setApplyDate(request.getApplyDate());
        overtime.setOvertimeDate(start.toLocalDate());
        overtime.setOvertimeType(request.getOvertimeType());
        overtime.setStartTime(TimeFormats.formatDateTime(start));
        overtime.setEndTime(TimeFormats.formatDateTime(end));
        overtime.setHours(hours);
        overtime.setActualHours(hours);
        overtime.setReason(request.getReason());
        // 允许草稿 -> 草稿 / 待审批，其他流转由状态机拦截
        overtime.setStatus(overtime.getStatus().transitTo(targetStatus));

        return convertToDTO(overtimeRepository.save(overtime));
    }

    @Transactional
    public OvertimeDTO approveOvertime(Long id, ApproveRequest request, User approver) {
        ApplicationStatus decision = validateDecision(request.getStatus());
        OvertimeApplication overtime = load(id);

        overtime.setStatus(overtime.getStatus().transitTo(decision));
        assertNotSelfApproval(overtime.getApplicant(), approver);

        overtime.setApprover(approver);
        overtime.setApproveTime(LocalDateTime.now());
        if (request.getRemark() != null) {
            overtime.setRemark(request.getRemark());
        }
        if (request.getSignatureData() != null) {
            overtime.setSignature(request.getSignatureData());
        }

        OvertimeApplication saved = overtimeRepository.save(overtime);
        approvalService.record(saved.getId(), APPLICATION_TYPE, approver, decision,
                request.getRemark(), request.getSignatureData());
        return convertToDTO(saved);
    }

    @Transactional
    public List<OvertimeDTO> batchApprove(BatchApproveRequest request, User approver) {
        ApplicationStatus decision = validateDecision(request.getStatus());
        List<OvertimeApplication> overtimes = overtimeRepository.findAllById(request.getIds());

        if (overtimes.size() != request.getIds().stream().distinct().count()) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_FOUND, "存在已删除的申请单，请刷新后重试");
        }

        // 先整体校验，全部合法后再统一写入，避免部分成功
        for (OvertimeApplication overtime : overtimes) {
            overtime.getStatus().transitTo(decision);
            assertNotSelfApproval(overtime.getApplicant(), approver);
        }

        LocalDateTime now = LocalDateTime.now();
        for (OvertimeApplication overtime : overtimes) {
            overtime.setApprover(approver);
            overtime.setApproveTime(now);
            overtime.setStatus(decision);
            if (request.getRemark() != null) {
                overtime.setRemark(request.getRemark());
            }
            if (request.getSignatureData() != null) {
                overtime.setSignature(request.getSignatureData());
            }
        }
        overtimeRepository.saveAll(overtimes);

        for (OvertimeApplication overtime : overtimes) {
            approvalService.record(overtime.getId(), APPLICATION_TYPE, approver, decision,
                    request.getRemark(), request.getSignatureData());
        }
        return overtimes.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private OvertimeApplication load(Long id) {
        return overtimeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND));
    }

    private OvertimeApplication loadOwnDraft(Long id, User currentUser) {
        OvertimeApplication overtime = load(id);
        if (!Objects.equals(overtime.getApplicant().getId(), currentUser.getId())) {
            throw new BusinessException(ErrorCode.APPLICANT_ONLY);
        }
        if (overtime.getStatus() != ApplicationStatus.DRAFT) {
            throw new BusinessException(ErrorCode.STATUS_TRANSITION_DENIED, "只有草稿状态的申请可以修改");
        }
        return overtime;
    }

    private void assertVisible(OvertimeApplication overtime, User currentUser) {
        boolean isOwner = Objects.equals(overtime.getApplicant().getId(), currentUser.getId());
        if (!isOwner && !SecurityUtils.isManagement(currentUser)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    /** 审批结论只能是「通过」或「驳回」，且必须是待审批状态可流转的目标。 */
    private ApplicationStatus validateDecision(ApplicationStatus decision) {
        if (decision != ApplicationStatus.APPROVED && decision != ApplicationStatus.REJECTED) {
            throw new BusinessException(ErrorCode.STATUS_TRANSITION_DENIED, "审批结论只能是通过或驳回");
        }
        return decision;
    }

    /** 提交动作只能落草稿或提交待审，杜绝客户端直接提交为已通过。 */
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
        dto.setStatus(overtime.getStatus() != null ? overtime.getStatus().name() : null);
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
