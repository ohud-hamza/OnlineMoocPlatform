package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Permission;

import java.util.List;

public interface PermissionService {

    Permission getPermissionById(Long id);

    List<Permission> getAllPermissions();

    Permission getPermissionByName(String name);

    Permission createPermission(Permission permission);

    Permission updatePermission(
            Long id,
            Permission updatedPermission);

    void deletePermission(Long id);
}
