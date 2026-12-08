package com.overtime.system.repository;

import com.overtime.system.entity.Approval;
import com.overtime.system.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    @EntityGraph(attributePaths = {"approver"})
    List<Approval> findByApplicationIdAndApplicationTypeOrderByApproveTimeDesc(Long applicationId, String applicationType);

    @EntityGraph(attributePaths = {"approver"})
    List<Approval> findByApproverOrderByApproveTimeDesc(User approver);
}
