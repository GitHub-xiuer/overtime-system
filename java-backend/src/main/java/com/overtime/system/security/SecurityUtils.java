package com.overtime.system.security;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;
import com.overtime.system.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 从 Spring Security 上下文中获取当前登录用户。
 * 改造前身份来自客户端自报的 X-Employee-No 请求头，可被任意伪造；
 * 现在唯一可信来源是 JwtAuthenticationFilter 校验通过后写入的 principal。
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof User user)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return user;
    }

    public static String currentEmployeeNo() {
        return currentUser().getEmployeeNo();
    }

    /** 是否为管理类角色（部门负责人 / HR / 系统管理员），可查看与审批全员单据。 */
    public static boolean isManagement(User user) {
        if (user == null || user.getRole() == null) {
            return false;
        }
        return switch (user.getRole()) {
            case LEADER, HR, ADMIN -> true;
            case EMPLOYEE -> false;
        };
    }
}
