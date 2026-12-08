package com.overtime.system.config;

import com.overtime.system.entity.User;
import com.overtime.system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 演示账号初始化。
 *
 * <p>改造前该组件无条件执行、且把初始密码硬编码为 "***REMOVED***"，生产启动即会创建可登录账号。
 * 现在只在 {@code app.init-demo-users=true} 时生效（默认关闭，仅 dev profile 打开），
 * 且初始密码由 {@code app.demo-password} 提供，不再内置默认值。
 */
@Component
@ConditionalOnProperty(name = "app.init-demo-users", havingValue = "true")
public class DataInitConfig implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitConfig.class);

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo-password:}")
    private String demoPassword;

    public DataInitConfig(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (demoPassword == null || demoPassword.length() < MIN_PASSWORD_LENGTH) {
            log.warn("app.demo-password 未配置或长度不足 {} 位，跳过演示账号初始化。", MIN_PASSWORD_LENGTH);
            return;
        }

        createIfAbsent("EMP001", "张三", User.Role.EMPLOYEE, "技术部", "开发工程师");
        createIfAbsent("LEAD001", "李经理", User.Role.LEADER, "技术部", "技术经理");
        createIfAbsent("HR001", "王HR", User.Role.HR, "人力资源部", "人事专员");
        createIfAbsent("ADMIN001", "系统管理员", User.Role.ADMIN, "IT部", "系统管理员");

        log.info("演示账号初始化完成（仅开发环境）");
    }

    private void createIfAbsent(String employeeNo, String name, User.Role role, String department, String position) {
        if (userRepository.findByEmployeeNo(employeeNo).isPresent()) {
            return;
        }
        User user = new User();
        user.setEmployeeNo(employeeNo);
        user.setName(name);
        user.setPassword(passwordEncoder.encode(demoPassword));
        user.setRole(role);
        user.setDepartment(department);
        user.setPosition(position);
        userRepository.save(user);
        log.info("已创建演示账号 {}", employeeNo);
    }
}
