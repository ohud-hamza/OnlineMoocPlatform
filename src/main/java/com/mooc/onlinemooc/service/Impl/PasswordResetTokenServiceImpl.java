package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.PasswordResetToken;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.PasswordResetTokenRepository;
import com.mooc.onlinemooc.service.PasswordResetTokenService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PasswordResetTokenServiceImpl
        implements PasswordResetTokenService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    public PasswordResetTokenServiceImpl(
            PasswordResetTokenRepository passwordResetTokenRepository) {
        this.passwordResetTokenRepository = passwordResetTokenRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PasswordResetToken getTokenById(Long id) {
        return passwordResetTokenRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "PasswordResetToken not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PasswordResetToken> getAllTokens() {
        return passwordResetTokenRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PasswordResetToken> getTokensByUser(Long userId) {
        return passwordResetTokenRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public PasswordResetToken getTokenByHash(String tokenHash) {
        return passwordResetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new NotFoundException(
                                "PasswordResetToken not found: "
                                        + tokenHash));
    }

    @Override
    public PasswordResetToken createToken(PasswordResetToken token) {
        return passwordResetTokenRepository.save(token);
    }

    @Override
    public PasswordResetToken consumeToken(Long id) {
        PasswordResetToken existingToken = getTokenById(id);

        if (existingToken.getUsedAt() != null) {
            throw new ConflictException(
                    "PasswordResetToken already used: " + id);
        }

        if (existingToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ConflictException(
                    "PasswordResetToken expired: " + id);
        }

        existingToken.setUsedAt(LocalDateTime.now());

        return passwordResetTokenRepository.save(existingToken);
    }

    @Override
    public void deleteToken(Long id) {
        PasswordResetToken token = getTokenById(id);
        passwordResetTokenRepository.delete(token);
    }
}
