package com.overtime.system.dto;

import com.overtime.system.entity.OvertimeApplication;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class OvertimeDTO {
    private Long id;
    private String applicantName;
    private String position;
    private LocalDate applyDate;
    private String overtimeType;
    private String applicantEmployeeNo;
    private String department;
    private LocalDate overtimeDate;
    private String startTime;
    private String endTime;
    private Double hours;
    private Double actualHours;
    private String reason;
    private String status;
    private String approverName;
    private String approverEmployeeNo;
    private java.time.LocalDateTime approveTime;
    private String remark;
    private String signature;
    private LocalDateTime createTime;
}
