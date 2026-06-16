package com.overtime.system.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LeaveDTO {
    private Long id;
    private String applicantEmployeeNo;
    private String applicantName;
    private String name;
    private String contact;
    private String leaveType;
    private String location;
    private String position;
    private String department;
    private LocalDate applyDate;
    private LocalDate leaveDate;
    private LocalDate leaveDateEnd;
    private String startTime;
    private String endTime;
    private Double hours;
    private Double actualHours;
    private String reason;
    private String workAgent;
    private String phone;
    private String status;
    private String approverName;
    private String approverEmployeeNo;
    private LocalDateTime approveTime;
    private String remark;
    private String signature;
    private LocalDateTime createTime;
}