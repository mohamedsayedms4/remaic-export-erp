package com.erp.controller;

import com.erp.entity.Role;
import com.erp.entity.User;
import com.erp.entity.UserRole;
import com.erp.repository.UserRepository;
import com.erp.service.AdminService;
import com.erp.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management for frontend settings")
public class UserController {

    private final AdminService adminService;
    private final AuthService authService;
    private final UserRepository userRepository;

    @GetMapping
    @Transactional
    @Operation(summary = "Get all users with their primary role and entity")
    public ResponseEntity<Page<Map<String, Object>>> getAllUsers(Pageable pageable) {
        Page<User> pageObjects = adminService.getAllUsers(pageable);
        List<Map<String, Object>> result = pageObjects.getContent().stream().map(u -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("username", u.getUsername());
            map.put("email", u.getEmail());
            map.put("isActive", u.getIsActive());
            map.put("createdAt", u.getCreatedAt());
            
            // Extract primary role and entity from userRoles
            List<String> roleNames = u.getUserRoles().stream()
                    .map(ur -> ur.getRole().getName())
                    .collect(Collectors.toList());
            map.put("roles", roleNames);
            
            if (!u.getUserRoles().isEmpty()) {
                UserRole primaryRole = u.getUserRoles().get(0);
                map.put("ownerType", primaryRole.getEntityType());
                map.put("ownerId", primaryRole.getEntityId());
            } else {
                map.put("ownerType", null);
                map.put("ownerId", null);
            }
            return map;
        }).collect(Collectors.toList());

        Page<Map<String, Object>> mappedPage = new PageImpl<>(result, pageable, pageObjects.getTotalElements());
        return ResponseEntity.ok(mappedPage);
    }

    @PostMapping
    @Operation(summary = "Create a new user with a specific role")
    public ResponseEntity<String> createUser(@RequestBody Map<String, Object> body) {
        String username = body.get("username").toString();
        String password = body.get("password").toString();
        String roleName = body.get("role").toString();
        
        String ownerType = body.containsKey("ownerType") && body.get("ownerType") != null ? body.get("ownerType").toString() : "GLOBAL";
        Long ownerId = body.containsKey("ownerId") && body.get("ownerId") != null && !body.get("ownerId").toString().isEmpty() && !body.get("ownerId").toString().equals("NaN") ? Long.valueOf(body.get("ownerId").toString()) : null;

        // Create user
        // Generate a random email if missing
        String email = username + "@local.dev";
        User newUser = authService.registerUser(username, email, password);

        // Assign role
        Role role = adminService.getAllRoles().stream()
                .filter(r -> r.getName().equals(roleName))
                .findFirst()
                .orElseGet(() -> adminService.createRole(roleName, roleName, "GLOBAL"));

        adminService.assignRoleToUser(newUser.getId(), role.getId(), ownerType, ownerId);

        return ResponseEntity.ok("User created");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok("User deleted");
    }
}
