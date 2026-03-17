package com.erp.controller;

import com.erp.dto.request.AssignRoleRequest;
import com.erp.dto.request.CreateRoleRequest;
import com.erp.entity.*;
import com.erp.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin — manage roles, permissions, and user assignments")
public class AdminController {

    private final AdminService adminService;

    // ─── Roles ───────────────────────────────────────────────────────────

    @GetMapping("/roles")
    @Operation(summary = "Get all roles")
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(adminService.getAllRoles());
    }

    @PostMapping("/roles")
    @Operation(summary = "Create new role")
    public ResponseEntity<Role> createRole(@RequestBody CreateRoleRequest req) {
        return ResponseEntity.ok(
            adminService.createRole(req.getName(), req.getDescription(), req.getScopeType())
        );
    }

    @PutMapping("/roles/{id}")
    @Operation(summary = "Update role name/description")
    public ResponseEntity<Role> updateRole(@PathVariable Long id,
                                            @RequestBody CreateRoleRequest req) {
        return ResponseEntity.ok(adminService.updateRole(id, req.getName(), req.getDescription()));
    }

    @DeleteMapping("/roles/{id}")
    @Operation(summary = "Delete a role")
    public ResponseEntity<String> deleteRole(@PathVariable Long id) {
        adminService.deleteRole(id);
        return ResponseEntity.ok("Role deleted");
    }

    // ─── Permissions ──────────────────────────────────────────────────────

    @GetMapping("/permissions")
    @Operation(summary = "Get all permissions")
    public ResponseEntity<List<Permission>> getAllPermissions() {
        return ResponseEntity.ok(adminService.getAllPermissions());
    }

    @PostMapping("/permissions")
    @Operation(summary = "Create new permission")
    public ResponseEntity<Permission> createPermission(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(adminService.createPermission(
            body.get("resource"), body.get("action"), body.get("description")
        ));
    }

    @PostMapping("/roles/{roleId}/permissions")
    @Operation(summary = "Assign permissions to role (replaces all existing)")
    public ResponseEntity<Role> assignPermissionsToRole(@PathVariable Long roleId,
                                                         @RequestBody Map<String, List<Long>> body) {
        return ResponseEntity.ok(adminService.assignPermissionsToRole(roleId, body.get("permissionIds")));
    }

    // ─── Users & Role Assignment ──────────────────────────────────────────

    @GetMapping("/users")
    @Operation(summary = "Get all users")
    public ResponseEntity<List<User>> getUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/users/{userId}/roles")
    @Operation(summary = "Get all roles for a user")
    public ResponseEntity<List<UserRole>> getUserRoles(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.getUserRoles(userId));
    }

    @PostMapping("/users/{userId}/assign-role")
    @Operation(summary = "Assign a role to a user on a specific entity")
    public ResponseEntity<UserRole> assignRole(@PathVariable Long userId,
                                                @RequestBody AssignRoleRequest req) {
        return ResponseEntity.ok(adminService.assignRoleToUser(
            userId, req.getRoleId(), req.getEntityType(), req.getEntityId()
        ));
    }

    @DeleteMapping("/user-roles/{userRoleId}")
    @Operation(summary = "Revoke a role from a user")
    public ResponseEntity<String> revokeRole(@PathVariable Long userRoleId) {
        adminService.revokeRoleFromUser(userRoleId);
        return ResponseEntity.ok("Role revoked");
    }

    @PatchMapping("/users/{userId}/toggle-active")
    @Operation(summary = "Activate or deactivate a user")
    public ResponseEntity<String> toggleActive(@PathVariable Long userId) {
        adminService.toggleUserActive(userId);
        return ResponseEntity.ok("User status toggled");
    }
}
