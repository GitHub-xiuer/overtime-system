package com.overtime.system.entity;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;

/**
 * 单据状态。替换原先散落在 10 余处的裸字符串 "DRAFT"/"PENDING"/"APPROVED"/"REJECTED"。
 *
 * <p>合法流转：
 * <pre>
 * DRAFT   -> DRAFT / PENDING
 * PENDING -> APPROVED / REJECTED
 * APPROVED / REJECTED 为终态，不可再流转
 * </pre>
 */
public enum ApplicationStatus {

    /** 草稿：仅本人可见可改 */
    DRAFT,
    /** 已提交，待审批 */
    PENDING,
    /** 审批通过（终态） */
    APPROVED,
    /** 审批驳回（终态） */
    REJECTED;

    public boolean isFinal() {
        return this == APPROVED || this == REJECTED;
    }

    public boolean canTransitTo(ApplicationStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case DRAFT -> target == DRAFT || target == PENDING;
            case PENDING -> target == APPROVED || target == REJECTED;
            case APPROVED, REJECTED -> false;
        };
    }

    /** 校验并返回目标状态，非法流转直接抛业务异常。 */
    public ApplicationStatus transitTo(ApplicationStatus target) {
        if (!canTransitTo(target)) {
            throw new BusinessException(ErrorCode.STATUS_TRANSITION_DENIED,
                    String.format("单据状态不允许从 %s 变更为 %s", this.name(),
                            target == null ? "null" : target.name()));
        }
        return target;
    }

    /** 提交单据时允许的目标状态：只能存草稿或提交待审，禁止客户端直接置为通过/驳回。 */
    public static boolean isSubmittable(ApplicationStatus target) {
        return target == DRAFT || target == PENDING;
    }
}
