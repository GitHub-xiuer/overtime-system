package com.overtime.system.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class OvertimeCreateRequest {
    private String applicantName;
    private String position;
    private LocalDate applyDate;
    private String overtimeType;
    private LocalDate overtimeDate;
    private String startTime;
    private String endTime;
    private Double hours;
    private Double actualHours;
    private String reason;
    private String status;
}
