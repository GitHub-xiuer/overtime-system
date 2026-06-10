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

    private String applicantName;
    private String position;
    private LocalDate applyDate;
    private LocalDate leaveDate;
    private String startTime;
    private String endTime;
    private Double hours;
    private Double actualHours;

    @Column(length = 1000)
    private String reason;

    private String status;

    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver;

    private String approverName;
    private String approverEmployeeNo;
    private LocalDateTime approveTime;

    @Column(columnDefinition = "TEXT")
    private String remark;

    @Column(columnDefinition = "TEXT")
    private String signature;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}