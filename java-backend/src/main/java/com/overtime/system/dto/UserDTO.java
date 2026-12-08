package com.overtime.system.dto;

import lombok.Data;

/**
 * 用户信息响应。改造前 UserDTO 同时充当请求与响应载体，现拆分为独立的请求 DTO。
 */
@Data
public class UserDTO {

    private Long id;
    private String employeeNo;
    private String name;
    private String role;
    private String department;
    private String position;
}
