package com.college.placement.config;

import com.college.placement.entity.Role;
import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import com.college.placement.repository.StudentRepository;
import com.college.placement.repository.UserRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provisions the initial ADMIN user and (optionally) student portal logins
 * for existing students in college_placement_db without altering student records.
 */
@Component
public class SecurityBootstrapConfig implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SecurityBootstrapConfig.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.bootstrap.enabled:true}")
    private boolean bootstrapEnabled;

    @Value("${app.security.admin.username:admin}")
    private String adminUsername;

    @Value("${app.security.admin.password:Admin@123}")
    private String adminPassword;

    @Value("${app.security.admin.full-name:Placement Administrator}")
    private String adminFullName;

    @Value("${app.security.admin.email:admin@college.edu}")
    private String adminEmail;

    @Value("${app.security.student.default-password:Student@123}")
    private String defaultStudentPassword;

    @Value("${app.security.student.auto-provision:true}")
    private boolean autoProvisionStudents;

    public SecurityBootstrapConfig(UserRepository userRepository,
                                   StudentRepository studentRepository,
                                   PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!bootstrapEnabled) {
            return;
        }
        try {
            if (!userRepository.existsByUsernameIgnoreCase(adminUsername)) {
                User admin = new User(
                        adminUsername,
                        passwordEncoder.encode(adminPassword),
                        adminFullName,
                        adminEmail,
                        Role.ADMIN,
                        null,
                        true
                );
                userRepository.save(admin);
                log.info("Provisioned default ADMIN account '{}'", adminUsername);
            }

            if (autoProvisionStudents) {
                List<Student> students = studentRepository.findAll();
                Set<Integer> existingStudentIds = new HashSet<>();
                for (User user : userRepository.findAll()) {
                    if (user.getStudent() != null) {
                        existingStudentIds.add(user.getStudent().getStudentId());
                    }
                }
                List<User> toCreate = new ArrayList<>();
                for (Student student : students) {
                    if (!existingStudentIds.contains(student.getStudentId())) {
                        toCreate.add(new User(
                                student.getRegisterNumber(),
                                passwordEncoder.encode(defaultStudentPassword),
                                student.getStudentName(),
                                student.getEmail(),
                                Role.STUDENT,
                                student,
                                true
                        ));
                    }
                }
                if (!toCreate.isEmpty()) {
                    userRepository.saveAll(toCreate);
                    log.info("Provisioned {} student login accounts (default password configured via env).", toCreate.size());
                }
            }
        } catch (Exception ex) {
            log.warn("Could not bootstrap user accounts. Ensure database/01_create_users_table.sql has been executed on college_placement_db. Cause: {}",
                    ex.getMessage());
        }
    }
}
