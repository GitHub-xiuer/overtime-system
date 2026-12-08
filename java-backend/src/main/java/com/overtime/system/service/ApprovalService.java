package com.overtime.system.service;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;
import com.overtime.system.dto.ApprovalDTO;
import com.overtime.system.entity.ApplicationStatus;
import com.overtime.system.entity.Approval;
import com.overtime.system.entity.User;
import com.overtime.system.repository.ApprovalRepository;
import com.overtime.system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 审批流水（audit trail）。
 *
 * <p>改造前这里是第二条独立的审批写路径（直接改单据状态），与 OvertimeService / LeaveService
 * 中的审批逻辑重复且缺少状态校验。现在只保留「记录流水」职责，审批动作统一由单据服务处理。
 */
@Service
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final UserRepository userRepository;

    public ApprovalService(ApprovalRepository approvalRepository, UserRepository userRepository) {
        this.approvalRepository = approvalRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void record(Long applicationId, String applicationType, User approver,
                       ApplicationStatus result, String remark, String signatureData) {
        Approval approval = new Approval();
        approval.setApplicationId(applicationId);
        approval.setApplicationType(applicationType);
        approval.setApprover(approver);
        approval.setApproveTime(LocalDateTime.now());
        approval.setResult(result.name());
        approval.setComment(remark);
        approval.setSignatureData(signatureData);
        approvalRepository.save(approval);
    }

    @Transactional(readOnly = true)
    public List<ApprovalDTO> listByApplication(Long applicationId, String applicationType) {
        return approvalRepository
                .findByApplicationIdAndApplicationTypeOrderByApproveTimeDesc(applicationId, applicationType)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ApprovalDTO> listByApprover(String approverEmployeeNo) {
        User approver = userRepository.findByEmployeeNo(approverEmployeeNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return approvalRepository.findByApproverOrderByApproveTimeDesc(approver)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ApprovalDTO convertToDTO(Approval approval) {
        ApprovalDTO dto = new ApprovalDTO();
        dto.setId(approval.getId());
        dto.setApplicationId(approval.getApplicationId());
        dto.setApplicationType(approval.getApplicationType());
        dto.setApproveTime(approval.getApproveTime());
        dto.setResult(approval.getResult());
        dto.setComment(approval.getComment());
        dto.setSignatureData(approval.getSignatureData());
        User approver = approval.getApprover();
        if (approver != null) {
            dto.setApproverName(approver.getName());
            dto.setApproverEmployeeNo(approver.getEmployeeNo());
        }
        return dto;
    }
}
