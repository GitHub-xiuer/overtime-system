package com.overtime.system.repository;

import com.overtime.system.entity.LeaveApplication;
import com.overtime.system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, Long> {
    List<LeaveApplication> findByApplicantOrderByCreateTimeDesc(User applicant);
    List<LeaveApplication> findByStatusOrderByCreateTimeDesc(String status);
    List<LeaveApplication> findByStatusOrderByApproveTimeDesc(String status);
}