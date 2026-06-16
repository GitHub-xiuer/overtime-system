package com.overtime.system.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LeaveCreateRequest {
    private String applicantName;
    private String contact;
    private String leaveType;
    private String location;
    private String position;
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
}