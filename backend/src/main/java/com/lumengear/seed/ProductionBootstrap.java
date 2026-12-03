package com.lumengear.seed;

import com.lumengear.domain.Role;
import com.lumengear.domain.UserAccount;
import com.lumengear.repo.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@Profile("prod")
public class ProductionBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductionBootstrap.class);
    private static final String DEV_SECRET_MARK = "lumengear-dev-secret";

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String jwtSecret;
    private final String adminUsername;
    private final String adminPassword;
    private final String adminName;

    public ProductionBootstrap(
            UserAccountRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${lumengear.jwt.secret}") String jwtSecret,
            @Value("${lumengear.bootstrap.admin-username}") String adminUsername,
            @Value("${lumengear.bootstrap.admin-password}") String adminPassword,
            @Value("${lumengear.bootstrap.admin-name}") String adminName) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtSecret = jwtSecret;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.adminName = adminName;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (jwtSecret == null
                || jwtSecret.isBlank()
                || jwtSecret.contains(DEV_SECRET_MARK)
                || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("生产环境的 JWT_SECRET 无效。请设置一个至少 32 个字符的随机字符串，不要使用开发默认值。");
        }
        if (users.count() > 0) {
            log.info("Production database already has users; initial admin password is ignored");
            return;
        }
        if (adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException("生产库还没有账号。请设置 INITIAL_ADMIN_PASSWORD（至少 8 位）后重新启动，系统只会创建这一个管理员。");
        }
        if (adminPassword.length() < 8) {
            throw new IllegalStateException("INITIAL_ADMIN_PASSWORD 至少 8 位。");
        }
        UserAccount admin = new UserAccount();
        admin.setUsername(adminUsername);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setDisplayName(adminName);
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        users.save(admin);
        log.info("Created the initial production admin {}", adminUsername);
    }
}
