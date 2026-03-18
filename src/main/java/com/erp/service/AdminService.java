package com.erp.service;

import com.erp.entity.*;
import com.erp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;

    // ─────────── Roles ───────────────────────────────────────────────

    public Role createRole(String name, String description, String scopeType) {
        if (roleRepository.findByName(name).isPresent())
            throw new RuntimeException("Role already exists: " + name);
        return roleRepository.save(Role.builder()
                .name(name).description(description).scopeType(scopeType).build());
    }

    public Role updateRole(Long id, String name, String description) {
        Role role = getRole(id);
        role.setName(name);
        role.setDescription(description);
        return roleRepository.save(role);
    }

    public void deleteRole(Long id) {
        roleRepository.deleteById(id);
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Role getRole(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found: " + id));
    }

    // ─────────── Permissions ─────────────────────────────────────────

    public Permission createPermission(String resource, String action, String description) {
        return permissionRepository.save(Permission.builder()
                .resource(resource).action(action).description(description).build());
    }

    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Transactional
    public Role assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        Role role = getRole(roleId);
        role.getRolePermissions().clear();
        roleRepository.saveAndFlush(role);

        for (Long permId : permissionIds) {
            Permission perm = permissionRepository.findById(permId)
                    .orElseThrow(() -> new RuntimeException("Permission not found: " + permId));
            role.getRolePermissions().add(
                RolePermission.builder().role(role).permission(perm).build()
            );
        }
        return roleRepository.save(role);
    }

    // ─────────── User-Role Assignment ────────────────────────────────

    public UserRole assignRoleToUser(Long userId, Long roleId, String entityType, Long entityId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        Role role = getRole(roleId);

        return userRoleRepository.save(UserRole.builder()
                .user(user).role(role)
                .entityType(entityType).entityId(entityId)
                .build());
    }

    public void revokeRoleFromUser(Long userRoleId) {
        userRoleRepository.deleteById(userRoleId);
    }

    public List<UserRole> getUserRoles(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        return userRoleRepository.findByUser(user);
    }

    // ─────────── Users ────────────────────────────────────────────────

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public void toggleUserActive(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        user.setIsActive(!user.getIsActive());
        userRepository.save(user);
    }
}
