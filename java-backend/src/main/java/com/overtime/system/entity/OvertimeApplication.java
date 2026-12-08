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
 * 加班申请单。
 *
 * <p>原实现同时存在 overtimeType 与从未使用的 type 两个字段，已删除冗余的 type。
 */
@Getter
@Setter
@Entity
@Table(name = "overtime_applications", indexes = {
        @Index(name = "idx_ot_applicant", columnList = "applicant_id"),
        @Index(name = "idx_ot_status", columnList = "status"),
        @Index(name = "idx_ot_create_time", columnList = "create_time")
})
public class OvertimeApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "applicant_id")
    private User applicant;

    private String applicantName;

    private String position;

    private LocalDate applyDate;

    private LocalDate overtimeDate;

    @Enumerated(EnumType.STRING)
    private OvertimeType overtimeType;

    /** 开始时间，统一规范为 yyyy-MM-dd'T'HH:mm:ss */
    private String startTime;

    /** 结束时间，统一规范为 yyyy-MM-dd'T'HH:mm:ss */
    private String endTime;

    private Double hours;

    private Double actualHours;

    @Column(length = 1000)
    private String reason;

    @Column(length = 500)
    private String remark;

    @Column(columnDefinition = "TEXT")
    private String signature;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver;

    private LocalDateTime approveTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (status == null) {
            status = ApplicationStatus.DRAFT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }

    public enum OvertimeType {
        WORKDAY, WEEKEND, HOLIDAY
    }
}
