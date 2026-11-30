package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.AuthToken;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserStatus;
import com.mooc.onlinemooc.repository.AuthTokenRepository;
import com.mooc.onlinemooc.service.AuthTokenService;
import com.mooc.onlinemooc.util.TokenHasher;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AuthTokenServiceImpl implements AuthTokenService {

    private final AuthTokenRepository authTokenRepository;

    private final Duration ttl;

    public AuthTokenServiceImpl(
            AuthTokenRepository authTokenRepository,
            @Value("${app.auth.token-ttl-hours:12}") long ttlHours) {

        this.authTokenRepository = authTokenRepository;
        this.ttl = Duration.ofHours(ttlHours);
    }

    @Override
    public IssuedToken issue(User user) {
        String rawToken = TokenHasher.generate();
        LocalDateTime expiresAt = LocalDateTime.now().plus(ttl);

        AuthToken token = new AuthToken();

        token.setUser(user);
        token.setTokenHash(TokenHasher.hash(rawToken));
        token.setExpiresAt(expiresAt);

        authTokenRepository.save(token);

        return new IssuedToken(rawToken, expiresAt);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TokenOwner> resolve(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return Optional.empty();
        }

        LocalDateTime now = LocalDateTime.now();

        return authTokenRepository.findByTokenHash(TokenHasher.hash(rawToken))
                .filter(token -> token.getRevokedAt() == null)
                .filter(token -> token.getExpiresAt().isAfter(now))
                .map(AuthToken::getUser)
                .filter(user -> !user.isDeleted())
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .map(user -> new TokenOwner(
                        user.getId(),
                        user.getEmail(),
                        user.getRole()));
    }

    @Override
    public void revoke(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        authTokenRepository.findByTokenHash(TokenHasher.hash(rawToken))
                .filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> {
                    token.setRevokedAt(LocalDateTime.now());
                    authTokenRepository.save(token);
                });
    }

    @Override
    public void revokeAll(User user) {
        List<AuthToken> activeTokens = authTokenRepository
                .findByUserIdAndRevokedAtIsNull(user.getId());

        LocalDateTime now = LocalDateTime.now();

        activeTokens.forEach(token -> token.setRevokedAt(now));

        authTokenRepository.saveAll(activeTokens);
    }
}
