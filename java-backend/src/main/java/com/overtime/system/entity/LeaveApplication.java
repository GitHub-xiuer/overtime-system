package com.overtime.system.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "leave_applications")
public class LeaveApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "applicant_id")
    private User applicant;

    @Column(name = "applicant_name")
    private String applicantName;

    @Column(name = "contact")
    private String contact;

    @Column(name = "leave_type")
    private String leaveType;

    @Column(name = "location")
    private String location;

    @Column(name = "leave_date_end")
    private LocalDate leaveDateEnd;

    @Column(name = "work_agent")
    private String workAgent;

    @Column(name = "phone")
    private String phone;

    @Column(name = "position")
    private String position;

    @Column(name = "apply_date")
    private LocalDate applyDate;

    @Column(name = "leave_date")
    private LocalDate leaveDate;

    @Column(name = "start_time")
    private String startTime;

    @Column(name = "end_time")
    private String endTime;

    @Column(name = "hours")
    private Double hours;

    @Column(name = "actual_hours")
    private Double actualHours;

    @Column(name = "reason", length = 1000)
    private String reason;

    @Column(name = "status")
    private String status;

    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver;

    @Column(name = "approver_name")
    private String approverName;

    @Column(name = "approver_employee_no")
    private String approverEmployeeNo;

    @Column(name = "approve_time")
    private LocalDateTime approveTime;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @Column(name = "signature", columnDefinition = "TEXT")
    private String signature;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (leaveType == null) leaveType = "OVERTIME_COMPENSATE";
        if (location == null) location = "广州";
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}