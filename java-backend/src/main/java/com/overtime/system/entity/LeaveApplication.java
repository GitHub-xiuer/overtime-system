package com.overtime.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 调休申请单。
 */
@Getter
@Setter
@Entity
@Table(name = "leave_applications", indexes = {
        @Index(name = "idx_leave_applicant", columnList = "applicant_id"),
        @Index(name = "idx_leave_status", columnList = "status"),
        @Index(name = "idx_leave_create_time", columnList = "create_time")
})
public class LeaveApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "applicant_id")
    private User applicant;

    @Column(name = "applicant_name")
    private String applicantName;

    private String contact;

    private String leaveType;

    private String location;

    @Column(name = "leave_date_end")
    private LocalDate leaveDateEnd;

    @Column(name = "work_agent")
    private String workAgent;

    private String phone;

    private String position;

    @Column(name = "apply_date")
    private LocalDate applyDate;

    @Column(name = "leave_date")
    private LocalDate leaveDate;

    /** 开始时间，HH:mm */
    @Column(name = "start_time")
    private String startTime;

    /** 结束时间，HH:mm */
    @Column(name = "end_time")
    private String endTime;

    private Double hours;

    private Double actualHours;

    @Column(length = 1000)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver;

    @Column(name = "approver_name")
    private String approverName;

    @Column(name = "approver_employee_no")
    private String approverEmployeeNo;

    @Column(name = "approve_time")
    private LocalDateTime approveTime;

    @Column(columnDefinition = "TEXT")
    private String remark;

    @Column(columnDefinition = "TEXT")
    private String signature;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (leaveType == null) {
            leaveType = "OVERTIME_COMPENSATE";
        }
        if (status == null) {
            status = ApplicationStatus.DRAFT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
