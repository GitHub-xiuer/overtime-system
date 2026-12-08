package com.overtime.system.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 签名响应。不直接暴露 Signature 实体，避免关联 User 的密码摘要随响应泄漏。
 */
@Data
public class SignatureDTO {

    private Long id;
    private String employeeNo;
    private String type;
    private String data;
    private String imageData;
    private String signature;
    private LocalDateTime updateTime;
}
