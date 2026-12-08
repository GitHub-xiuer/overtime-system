package com.overtime.system.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 系统用户。
 *
 * <p>使用 {@code @Getter/@Setter} 而非 {@code @Data}：Lombok 为实体生成的
 * toString/equals/hashCode 会隐式访问关联对象，容易引发懒加载异常与循环引用。
 */
@Getter
@Setter
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_employee_no", columnList = "employee_no", unique = true),
        @Index(name = "idx_users_role", columnList = "role")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 预留：微信 openId，用于后续小程序静默登录 */
    @Column(unique = true)
    private String openId;

    @Column(unique = true, nullable = false)
    private String employeeNo;

    /** BCrypt 摘要。禁止出现在任何对外响应中，故显式忽略序列化。 */
    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    private String department;

    private String position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.EMPLOYEE;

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

    public enum Role {
        EMPLOYEE, LEADER, HR, ADMIN
    }
}
