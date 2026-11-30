package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Permission;
import com.mooc.onlinemooc.entity.Role;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.PermissionRepository;
import com.mooc.onlinemooc.repository.RoleRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.RoleService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;

    public RoleServiceImpl(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Role getRoleById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Role not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Role getRoleByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Role not found: " + name));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<User> getRoleUsers(Long id) {
        return getRoleById(id).getUsers();
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Permission> getRolePermissions(Long id) {
        return getRoleById(id).getPermissions();
    }

    @Override
    public Role createRole(Role role) {
        return roleRepository.save(role);
    }

    @Override
    public Role updateRole(
            Long id,
            Role updatedRole) {
        Role existingRole = getRoleById(id);

        if (updatedRole.getName() != null) {
            existingRole.setName(updatedRole.getName());
        }

        existingRole.setDescription(updatedRole.getDescription());

        return roleRepository.save(existingRole);
    }

    @Override
    public Role addUserToRole(
            Long roleId,
            Long userId) {
        Role role = getRoleById(roleId);

        role.getUsers().add(getUser(userId));

        return roleRepository.save(role);
    }

    @Override
    public Role removeUserFromRole(
            Long roleId,
            Long userId) {
        Role role = getRoleById(roleId);

        role.getUsers().removeIf(user ->
                user.getId().equals(userId));

        return roleRepository.save(role);
    }

    @Override
    public Role addPermissionToRole(
            Long roleId,
            Long permissionId) {
        Role role = getRoleById(roleId);

        role.getPermissions().add(getPermission(permissionId));

        return roleRepository.save(role);
    }

    @Override
    public Role removePermissionFromRole(
            Long roleId,
            Long permissionId) {
        Role role = getRoleById(roleId);

        role.getPermissions().removeIf(permission ->
                permission.getId().equals(permissionId));

        return roleRepository.save(role);
    }

    @Override
    public void deleteRole(Long id) {
        Role role = getRoleById(id);
        roleRepository.delete(role);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "User not found: " + userId));
    }

    private Permission getPermission(Long permissionId) {
        return permissionRepository.findById(permissionId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Permission not found: "
                                        + permissionId));
    }
}
