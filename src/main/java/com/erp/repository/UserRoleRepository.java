package com.erp.repository;

import com.erp.entity.Permission;
import com.erp.entity.User;
import com.erp.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUser(User user);

    List<UserRole> findByUserAndEntityTypeAndEntityId(User user, String entityType, Long entityId);

    /**
     * Fetch all permissions for a user on a given entity (also includes GLOBAL roles).
     */
    @Query("""
        SELECT rp.permission FROM UserRole ur
        JOIN ur.role r
        JOIN r.rolePermissions rp
        WHERE ur.user = :user
        AND (
            (ur.entityType = :entityType AND ur.entityId = :entityId)
            OR ur.entityType = 'GLOBAL'
        )
    """)
    List<Permission> findPermissionsForUserAndEntity(
            @Param("user") User user,
            @Param("entityType") String entityType,
            @Param("entityId") Long entityId
    );
}
