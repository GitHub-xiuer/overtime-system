package com.overtime.system.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "overtime_applications")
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
    
    private String startTime;
    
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
    private OvertimeType type;

    private String status;
    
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
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
    
    public enum OvertimeType {
        WORKDAY, WEEKEND, HOLIDAY
    }
}
