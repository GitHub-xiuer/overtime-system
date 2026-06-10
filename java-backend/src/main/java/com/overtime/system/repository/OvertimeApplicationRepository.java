package com.overtime.system.repository;

import com.overtime.system.entity.OvertimeApplication;
import com.overtime.system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OvertimeApplicationRepository extends JpaRepository<OvertimeApplication, Long> {
    List<OvertimeApplication> findByApplicantOrderByCreateTimeDesc(User applicant);
    List<OvertimeApplication> findByStatusOrderByCreateTimeDesc(String status);
    List<OvertimeApplication> findByStatusOrderByApproveTimeDesc(String status);
}
