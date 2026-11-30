package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.User;

/**
 * The second factor: a six digit code mailed to the account, valid for a short
 * window and for a limited number of guesses.
 */
public interface TwoFactorService {

    // The raw code is handed back only so the caller can mail it; the row
    // keeps the digest
    record Challenge(Long challengeId, String code) {
    }

    Challenge startChallenge(User user);

    // Returns the account the challenge belongs to once the code matches
    User verify(Long challengeId, String code);
}
