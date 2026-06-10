package com.overtime.system.config;

import com.overtime.system.entity.User;
import com.overtime.system.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitConfig(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 创建测试用户
        if (userRepository.findByEmployeeNo("EMP001").isEmpty()) {
            User emp = new User();
            emp.setEmployeeNo("EMP001");
            emp.setPassword(passwordEncoder.encode("***REMOVED***"));
            emp.setName("张三");
            emp.setRole(User.Role.EMPLOYEE);
            emp.setDepartment("技术部");
            emp.setPosition("开发工程师");
            userRepository.save(emp);
        }

        if (userRepository.findByEmployeeNo("LEAD001").isEmpty()) {
            User lead = new User();
            lead.setEmployeeNo("LEAD001");
            lead.setPassword(passwordEncoder.encode("***REMOVED***"));
            lead.setName("李经理");
            lead.setRole(User.Role.LEADER);
            lead.setDepartment("技术部");
            lead.setPosition("技术经理");
            userRepository.save(lead);
        }

        if (userRepository.findByEmployeeNo("HR001").isEmpty()) {
            User hr = new User();
            hr.setEmployeeNo("HR001");
            hr.setPassword(passwordEncoder.encode("***REMOVED***"));
            hr.setName("王HR");
            hr.setRole(User.Role.HR);
            hr.setDepartment("人力资源部");
            hr.setPosition("人事专员");
            userRepository.save(hr);
        }

        if (userRepository.findByEmployeeNo("ADMIN001").isEmpty()) {
            User admin = new User();
            admin.setEmployeeNo("ADMIN001");
            admin.setPassword(passwordEncoder.encode("***REMOVED***"));
            admin.setName("系统管理员");
            admin.setRole(User.Role.ADMIN);
            admin.setDepartment("IT部");
            admin.setPosition("系统管理员");
            userRepository.save(admin);
        }

        System.out.println("测试用户初始化完成！");
    }
}
