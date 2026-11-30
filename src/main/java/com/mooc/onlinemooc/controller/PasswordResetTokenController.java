package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.PasswordResetToken;
import com.mooc.onlinemooc.service.PasswordResetTokenService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/password-reset-tokens")
public class PasswordResetTokenController {

    private final PasswordResetTokenService passwordResetTokenService;

    public PasswordResetTokenController(
            PasswordResetTokenService passwordResetTokenService) {
        this.passwordResetTokenService = passwordResetTokenService;
    }

    // Get all reset tokens
    @GetMapping
    public ResponseEntity<List<PasswordResetToken>> getAllTokens() {
        return ResponseEntity.ok(
                passwordResetTokenService.getAllTokens());
    }

    // Get reset token by ID
    @GetMapping("/{id}")
    public ResponseEntity<PasswordResetToken> getTokenById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                passwordResetTokenService.getTokenById(id));
    }

    // Get all reset tokens of a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PasswordResetToken>> getTokensByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                passwordResetTokenService.getTokensByUser(userId));
    }

    // Get a reset token by its hash
    @GetMapping("/hash/{tokenHash}")
    public ResponseEntity<PasswordResetToken> getTokenByHash(
            @PathVariable String tokenHash) {
        return ResponseEntity.ok(
                passwordResetTokenService.getTokenByHash(tokenHash));
    }

    // Create a reset token
    @PostMapping
    public ResponseEntity<PasswordResetToken> createToken(
            @RequestBody PasswordResetToken token) {
        PasswordResetToken createdToken =
                passwordResetTokenService.createToken(token);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdToken);
    }

    // Consume a reset token
    @PutMapping("/{id}/consume")
    public ResponseEntity<PasswordResetToken> consumeToken(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                passwordResetTokenService.consumeToken(id));
    }

    // Delete a reset token
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteToken(
            @PathVariable Long id) {
        passwordResetTokenService.deleteToken(id);
        return ResponseEntity.noContent().build();
    }
}
