package com.erp.service;

import com.erp.entity.Permission;
import com.erp.entity.User;
import com.erp.repository.UserRepository;
import com.erp.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;

    /**
     * Check if authenticated user has a specific permission on a given entity.
     */
    public boolean hasPermission(String username, String resource, String action,
                                  String entityType, Long entityId) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null || !user.getIsActive()) return false;

        List<Permission> perms = userRoleRepository
                .findPermissionsForUserAndEntity(user, entityType, entityId);

        return perms.stream()
                .anyMatch(p -> p.getResource().equals(resource) && p.getAction().equals(action));
    }

    /**
     * Get all permissions for a user on a given entity.
     */
    public List<Permission> getUserPermissions(String username, String entityType, Long entityId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userRoleRepository.findPermissionsForUserAndEntity(user, entityType, entityId);
    }
}
