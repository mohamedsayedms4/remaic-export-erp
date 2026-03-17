package com.erp.config;

import com.erp.entity.*;
import com.erp.repository.*;
import com.erp.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AuthService authService;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // Fix admin password if it's blank (from a failed previous seed)
        userRepository.findByUsername("admin").ifPresent(admin -> {
            if (admin.getPassword() == null || admin.getPassword().isBlank()) {
                log.warn("⚠️ Admin user has blank password — fixing now...");
                admin.setPassword(passwordEncoder.encode("admin123"));
                userRepository.save(admin);
                log.info("✅ Admin password fixed.");
            }
        });

        if (userRepository.count() > 0) return;

        log.info("Seeding initial data...");

        // ─── Default Permissions ───────────────────────────────────────
        List<String[]> defaultPerms = List.of(
                new String[]{"products",       "read"},
                new String[]{"products",       "write"},
                new String[]{"products",       "delete"},
                new String[]{"inventory",      "read"},
                new String[]{"inventory",      "write"},
                new String[]{"inventory",      "transfer"},
                new String[]{"invoices",       "read"},
                new String[]{"invoices",       "write"},
                new String[]{"invoices",       "approve"},
                new String[]{"invoices",       "delete"},
                new String[]{"expenses",       "read"},
                new String[]{"expenses",       "write"},
                new String[]{"expenses",       "delete"},
                new String[]{"debts",          "read"},
                new String[]{"debts",          "write"},
                new String[]{"debts",          "mark-paid"},
                new String[]{"treasury",       "read"},
                new String[]{"treasury",       "deposit"},
                new String[]{"treasury",       "withdraw"},
                new String[]{"checks",         "read"},
                new String[]{"checks",         "write"},
                new String[]{"checks",         "update-status"},
                new String[]{"suppliers",      "read"},
                new String[]{"suppliers",      "write"},
                new String[]{"suppliers",      "delete"},
                new String[]{"employees",      "read"},
                new String[]{"employees",      "write"},
                new String[]{"employees",      "delete"},
                new String[]{"salaries",       "read"},
                new String[]{"salaries",       "write"},
                new String[]{"salaries",       "approve"},
                new String[]{"roles",          "read"},
                new String[]{"roles",          "write"},
                new String[]{"roles",          "assign"},
                new String[]{"exchange-rates", "read"},
                new String[]{"exchange-rates", "write"},
                new String[]{"reports",        "read"}
        );

        for (String[] p : defaultPerms) {
            permissionRepository.save(Permission.builder()
                    .resource(p[0]).action(p[1])
                    .description(p[0] + ":" + p[1])
                    .build());
        }

        // ─── SUPER_ADMIN Role ──────────────────────────────────────────
        Role adminRole = roleRepository.save(Role.builder()
                .name("SUPER_ADMIN")
                .description("Full access to everything")
                .scopeType("GLOBAL")
                .build());

        List<Permission> allPerms = permissionRepository.findAll();
        for (Permission perm : allPerms) {
            adminRole.getRolePermissions().add(
                RolePermission.builder().role(adminRole).permission(perm).build()
            );
        }
        roleRepository.save(adminRole);

        // ─── Admin User ────────────────────────────────────────────────
        var admin = authService.registerUser("admin", "admin@erp.com", "admin123");

        userRoleRepository.save(UserRole.builder()
                .user(admin)
                .role(adminRole)
                .entityType("GLOBAL")
                .build());

        log.info("✅ Seeded: admin user + SUPER_ADMIN role + {} permissions", allPerms.size());
    }
}
