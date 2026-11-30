package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.PasswordResetToken;

import java.util.List;

public interface PasswordResetTokenService {

    PasswordResetToken getTokenById(Long id);

    List<PasswordResetToken> getAllTokens();

    List<PasswordResetToken> getTokensByUser(Long userId);

    PasswordResetToken getTokenByHash(String tokenHash);

    PasswordResetToken createToken(PasswordResetToken token);

    PasswordResetToken consumeToken(Long id);

    void deleteToken(Long id);
}
