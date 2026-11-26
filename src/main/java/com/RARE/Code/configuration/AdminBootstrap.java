package com.RARE.Code.configuration;

import com.RARE.Code.entity.Role;
import com.RARE.Code.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserService userService;
    private final String email;
    private final String password;
    private final String name;

    public AdminBootstrap(UserService userService,
                          @Value("${rare.bootstrap.admin.email:}") String email,
                          @Value("${rare.bootstrap.admin.password:}") String password,
                          @Value("${rare.bootstrap.admin.name:RARE Administrator}") String name) {
        this.userService = userService;
        this.email = email;
        this.password = password;
        this.name = name;
    }

    @Override
    public void run(String... args) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            logger.warn("Admin bootstrap skipped. Set RARE_ADMIN_EMAIL and RARE_ADMIN_PASSWORD to create the first administrator.");
            return;
        }
        userService.ensureAccount(name, email, "0000000000", password, Role.ADMIN);
        logger.info("Admin account is ready for {}", email.trim().toLowerCase());
    }
}
