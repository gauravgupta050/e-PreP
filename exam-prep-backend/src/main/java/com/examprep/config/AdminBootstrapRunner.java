package com.examprep.config;

import com.examprep.model.Role;
import com.examprep.model.User;
import com.examprep.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);
    private final AppProperties props;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrapRunner(AppProperties props, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.props = props;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        String email = props.getBootstrap().getAdminEmail();
        String pass = props.getBootstrap().getAdminPassword();
        if (email == null || email.isBlank() || pass == null || pass.isBlank()) return;
        String normalized = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalized)) return;

        User admin = new User();
        admin.setFullName(props.getBootstrap().getAdminName());
        admin.setEmail(normalized);
        admin.setPasswordHash(passwordEncoder.encode(pass));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        userRepository.save(admin);
        log.info("Bootstrapped ADMIN user: {}", normalized);
    }
}
