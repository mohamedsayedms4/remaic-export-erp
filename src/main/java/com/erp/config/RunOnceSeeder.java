package com.erp.config;

import com.erp.entity.*;
import com.erp.repository.*;
import com.erp.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Order(3)
@RequiredArgsConstructor
@Slf4j
public class RunOnceSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AuthService authService;
    private final UserRoleRepository userRoleRepository;
    private final PermissionRepository permissionRepository;
    private final WarehouseRepository warehouseRepository;
    private final RetailStoreRepository retailStoreRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Checking for missing Warehouse/Retail Managers...");

        List<Warehouse> warehouses = warehouseRepository.findAll();
        List<RetailStore> retails = retailStoreRepository.findAll();

        if (warehouses.isEmpty() || retails.isEmpty()) {
            return;
        }

        if (roleRepository.findByName("WAREHOUSE_MANAGER").isEmpty()) {
            Role whRole = roleRepository.save(Role.builder()
                .name("WAREHOUSE_MANAGER")
                .description("إدارة المخزن بالكامل")
                .scopeType("WAREHOUSE")
                .build());
            
            List<Permission> allPerms = permissionRepository.findAll();
            whRole.setRolePermissions(new java.util.ArrayList<>());
            for (Permission p : allPerms) {
                whRole.getRolePermissions().add(RolePermission.builder().role(whRole).permission(p).build());
            }
            roleRepository.save(whRole);
            
            User whUser = userRepository.findByUsername("warehouse").orElse(null);
            if(whUser == null) {
                whUser = authService.registerUser("warehouse", "warehouse@remarcgroup.com", "warehouse123");
            }
            
            userRoleRepository.save(UserRole.builder()
                .user(whUser)
                .role(whRole)
                .entityType("WAREHOUSE")
                .entityId(warehouses.get(0).getId())
                .build());
            log.info("  ✓ Warehouse role and user seeded (RunOnce)");
        }

        if (roleRepository.findByName("RETAIL_MANAGER").isEmpty()) {
            Role rtRole = roleRepository.save(Role.builder()
                .name("RETAIL_MANAGER")
                .description("إدارة محل التجزئة بالكامل")
                .scopeType("RETAIL")
                .build());
            
            List<Permission> allPerms = permissionRepository.findAll();
            rtRole.setRolePermissions(new java.util.ArrayList<>());
            for (Permission p : allPerms) {
                rtRole.getRolePermissions().add(RolePermission.builder().role(rtRole).permission(p).build());
            }
            roleRepository.save(rtRole);
            
            User rtUser = userRepository.findByUsername("store").orElse(null);
            if(rtUser == null) {
                rtUser = authService.registerUser("store", "store@remarcgroup.com", "store123");
            }
            
            userRoleRepository.save(UserRole.builder()
                .user(rtUser)
                .role(rtRole)
                .entityType("RETAIL")
                .entityId(retails.get(0).getId())
                .build());
            log.info("  ✓ Retail store role and user seeded (RunOnce)");
        }
    }
}
