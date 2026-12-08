package com.overtime.system.repository;

import com.overtime.system.entity.ApplicationStatus;
import com.overtime.system.entity.LeaveApplication;
import com.overtime.system.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 查询方法统一加上 {@code @EntityGraph}，一次性抓取 applicant/approver，避免 N+1 查询。
 */
@Repository
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, Long> {

    @EntityGraph(attributePaths = {"applicant", "approver"})
    List<LeaveApplication> findByApplicantOrderByCreateTimeDesc(User applicant);

    @EntityGraph(attributePaths = {"applicant", "approver"})
    List<LeaveApplication> findByStatusOrderByCreateTimeDesc(ApplicationStatus status);

    @EntityGraph(attributePaths = {"applicant", "approver"})
    List<LeaveApplication> findByStatusOrderByApproveTimeDesc(ApplicationStatus status);
}
