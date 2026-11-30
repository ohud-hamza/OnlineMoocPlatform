package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Permission;
import com.mooc.onlinemooc.service.PermissionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permissions")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(
            PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    // Get all permissions
    @GetMapping
    public ResponseEntity<List<Permission>> getAllPermissions() {
        return ResponseEntity.ok(
                permissionService.getAllPermissions());
    }

    // Get permission by ID
    @GetMapping("/{id}")
    public ResponseEntity<Permission> getPermissionById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                permissionService.getPermissionById(id));
    }

    // Get permission by name
    @GetMapping("/name/{name}")
    public ResponseEntity<Permission> getPermissionByName(
            @PathVariable String name) {
        return ResponseEntity.ok(
                permissionService.getPermissionByName(name));
    }

    // Create a permission
    @PostMapping
    public ResponseEntity<Permission> createPermission(
            @RequestBody Permission permission) {
        Permission createdPermission =
                permissionService.createPermission(permission);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdPermission);
    }

    // Update a permission
    @PutMapping("/{id}")
    public ResponseEntity<Permission> updatePermission(
            @PathVariable Long id,
            @RequestBody Permission permission) {
        return ResponseEntity.ok(
                permissionService.updatePermission(id, permission));
    }

    // Delete a permission
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePermission(
            @PathVariable Long id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }
}
