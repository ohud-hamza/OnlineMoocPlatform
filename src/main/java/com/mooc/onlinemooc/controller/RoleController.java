package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.UserResponse;
import com.mooc.onlinemooc.entity.Permission;
import com.mooc.onlinemooc.entity.Role;
import com.mooc.onlinemooc.service.RoleService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    // Get all roles
    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(
                roleService.getAllRoles());
    }

    // Get role by ID
    @GetMapping("/{id}")
    public ResponseEntity<Role> getRoleById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                roleService.getRoleById(id));
    }

    // Get role by name
    @GetMapping("/name/{name}")
    public ResponseEntity<Role> getRoleByName(
            @PathVariable String name) {
        return ResponseEntity.ok(
                roleService.getRoleByName(name));
    }

    // Get all users assigned to a role
    @GetMapping("/{id}/users")
    public ResponseEntity<Set<UserResponse>> getRoleUsers(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                roleService.getRoleUsers(id)
                        .stream()
                        .map(UserResponse::from)
                        .collect(Collectors.toSet()));
    }

    // Get all permissions granted to a role
    @GetMapping("/{id}/permissions")
    public ResponseEntity<Set<Permission>> getRolePermissions(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                roleService.getRolePermissions(id));
    }

    // Create a role
    @PostMapping
    public ResponseEntity<Role> createRole(
            @RequestBody Role role) {
        Role createdRole = roleService.createRole(role);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdRole);
    }

    // Update a role
    @PutMapping("/{id}")
    public ResponseEntity<Role> updateRole(
            @PathVariable Long id,
            @RequestBody Role role) {
        return ResponseEntity.ok(
                roleService.updateRole(id, role));
    }

    // Assign a user to a role
    @PutMapping("/{id}/users/{userId}")
    public ResponseEntity<Role> addUserToRole(
            @PathVariable Long id,
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                roleService.addUserToRole(id, userId));
    }

    // Remove a user from a role
    @DeleteMapping("/{id}/users/{userId}")
    public ResponseEntity<Void> removeUserFromRole(
            @PathVariable Long id,
            @PathVariable Long userId) {
        roleService.removeUserFromRole(id, userId);
        return ResponseEntity.noContent().build();
    }

    // Grant a permission to a role
    @PutMapping("/{id}/permissions/{permissionId}")
    public ResponseEntity<Role> addPermissionToRole(
            @PathVariable Long id,
            @PathVariable Long permissionId) {
        return ResponseEntity.ok(
                roleService.addPermissionToRole(id, permissionId));
    }

    // Revoke a permission from a role
    @DeleteMapping("/{id}/permissions/{permissionId}")
    public ResponseEntity<Void> removePermissionFromRole(
            @PathVariable Long id,
            @PathVariable Long permissionId) {
        roleService.removePermissionFromRole(id, permissionId);
        return ResponseEntity.noContent().build();
    }

    // Delete a role
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(
            @PathVariable Long id) {
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }
}
