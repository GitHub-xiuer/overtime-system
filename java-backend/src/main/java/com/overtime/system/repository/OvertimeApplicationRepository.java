package com.overtime.system.repository;

import com.overtime.system.entity.ApplicationStatus;
import com.overtime.system.entity.OvertimeApplication;
import com.overtime.system.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 查询方法统一加上 {@code @EntityGraph}，一次性抓取 applicant/approver，
 * 避免列表转 DTO 时逐条懒加载造成的 N+1 查询。
 */
@Repository
public interface OvertimeApplicationRepository extends JpaRepository<OvertimeApplication, Long> {

    @EntityGraph(attributePaths = {"applicant", "approver"})
    List<OvertimeApplication> findByApplicantOrderByCreateTimeDesc(User applicant);

    @EntityGraph(attributePaths = {"applicant", "approver"})
    List<OvertimeApplication> findByStatusOrderByCreateTimeDesc(ApplicationStatus status);

    @EntityGraph(attributePaths = {"applicant", "approver"})
    List<OvertimeApplication> findByStatusOrderByApproveTimeDesc(ApplicationStatus status);
}
