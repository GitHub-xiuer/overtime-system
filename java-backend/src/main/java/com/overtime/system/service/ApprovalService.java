package com.overtime.system.service;

import com.overtime.system.entity.Approval;
import com.overtime.system.entity.User;
import com.overtime.system.repository.ApprovalRepository;
import com.overtime.system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final UserRepository userRepository;

    public ApprovalService(ApprovalRepository approvalRepository, UserRepository userRepository) {
        this.approvalRepository = approvalRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Approval approve(Long applicationId, String applicationType, String approverEmployeeNo,
                           String result, String comment, String signatureData) {
        User approver = userRepository.findByEmployeeNo(approverEmployeeNo)
                .orElseThrow(() -> new RuntimeException("审批人不存在"));

        Approval approval = new Approval();
        approval.setApplicationId(applicationId);
        approval.setApplicationType(applicationType);
        approval.setApprover(approver);
        approval.setApproveTime(LocalDateTime.now());
        approval.setResult(result);
        approval.setComment(comment);
        approval.setSignatureData(signatureData);

        return approvalRepository.save(approval);
    }

    public List<Approval> getApprovalsByApplication(Long applicationId, String applicationType) {
        return approvalRepository.findByApplicationIdAndApplicationTypeOrderByApproveTimeDesc(
                applicationId, applicationType);
    }

    public List<Approval> getApprovalsByApprover(String approverEmployeeNo) {
        User approver = userRepository.findByEmployeeNo(approverEmployeeNo)
                .orElseThrow(() -> new RuntimeException("审批人不存在"));
        return approvalRepository.findByApproverOrderByApproveTimeDesc(approver);
    }
}
