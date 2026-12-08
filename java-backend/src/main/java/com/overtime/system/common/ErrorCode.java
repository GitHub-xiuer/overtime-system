package com.overtime.system.common;

import org.springframework.http.HttpStatus;

/**
 * 统一错误码。code 为业务码，httpStatus 为对应的 HTTP 语义状态码。
 * 业务码分段：1xxx 通用、2xxx 用户与认证、3xxx 单据、4xxx 签名。
 */
public enum ErrorCode {

    SUCCESS(0, "成功", HttpStatus.OK),

    PARAM_INVALID(1001, "参数校验失败", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(1002, "未登录或登录状态已失效", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(1003, "没有操作权限", HttpStatus.FORBIDDEN),
    REQUEST_BODY_INVALID(1004, "请求体格式错误", HttpStatus.BAD_REQUEST),

    USER_NOT_FOUND(2001, "用户不存在", HttpStatus.NOT_FOUND),
    // 密码错误刻意使用 400 而不是 401：401 会触发前端清空 token 并跳转登录页
    PASSWORD_ERROR(2002, "工号或密码错误", HttpStatus.BAD_REQUEST),
    EMPLOYEE_NO_EXISTS(2003, "工号已存在", HttpStatus.CONFLICT),

    APPLICATION_NOT_FOUND(3001, "申请单不存在", HttpStatus.NOT_FOUND),
    STATUS_TRANSITION_DENIED(3002, "当前单据状态不允许该操作", HttpStatus.CONFLICT),
    APPROVER_NOT_ALLOWED(3003, "您没有该单据的审批权限", HttpStatus.FORBIDDEN),
    APPLICANT_ONLY(3004, "只能操作自己的申请单", HttpStatus.FORBIDDEN),
    TIME_RANGE_INVALID(3005, "结束时间必须晚于开始时间", HttpStatus.BAD_REQUEST),

    SIGNATURE_NOT_FOUND(4001, "签名不存在", HttpStatus.NOT_FOUND),

    INTERNAL_ERROR(9999, "系统繁忙，请稍后重试", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
