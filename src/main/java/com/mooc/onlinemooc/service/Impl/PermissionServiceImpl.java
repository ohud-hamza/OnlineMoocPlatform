package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Permission;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.PermissionRepository;
import com.mooc.onlinemooc.service.PermissionService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionServiceImpl(
            PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Permission getPermissionById(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Permission not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Permission getPermissionByName(String name) {
        return permissionRepository.findByName(name)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Permission not found: " + name));
    }

    @Override
    public Permission createPermission(Permission permission) {
        return permissionRepository.save(permission);
    }

    @Override
    public Permission updatePermission(
            Long id,
            Permission updatedPermission) {
        Permission existingPermission = getPermissionById(id);

        if (updatedPermission.getName() != null) {
            existingPermission.setName(
                    updatedPermission.getName());
        }

        existingPermission.setDescription(
                updatedPermission.getDescription());

        return permissionRepository.save(existingPermission);
    }

    @Override
    public void deletePermission(Long id) {
        Permission permission = getPermissionById(id);
        permissionRepository.delete(permission);
    }
}
