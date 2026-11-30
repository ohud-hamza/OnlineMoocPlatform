package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Permission;
import com.mooc.onlinemooc.entity.Role;
import com.mooc.onlinemooc.entity.User;

import java.util.List;
import java.util.Set;

public interface RoleService {

    Role getRoleById(Long id);

    List<Role> getAllRoles();

    Role getRoleByName(String name);

    Set<User> getRoleUsers(Long id);

    Set<Permission> getRolePermissions(Long id);

    Role createRole(Role role);

    Role updateRole(
            Long id,
            Role updatedRole);

    Role addUserToRole(
            Long roleId,
            Long userId);

    Role removeUserFromRole(
            Long roleId,
            Long userId);

    Role addPermissionToRole(
            Long roleId,
            Long permissionId);

    Role removePermissionFromRole(
            Long roleId,
            Long permissionId);

    void deleteRole(Long id);
}
