package com.overtime.system.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "approvals")
public class Approval {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long applicationId;
    
    private String applicationType;
    
    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver;
    
    private LocalDateTime approveTime;
    
    private String result;
    
    @Column(length = 500)
    private String comment;
    
    @Column(columnDefinition = "TEXT")
    private String signatureData;
    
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
