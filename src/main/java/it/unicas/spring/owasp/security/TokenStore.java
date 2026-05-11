package it.unicas.spring.owasp.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ====================================================================================
 *  WARNING: VULNERABILITY A07 - Identification and Authentication Failures
 *  Intentionally INSECURE token system for educational purposes
 * ====================================================================================
 *
 *  PROBLEMS WITH THIS SYSTEM:
 *
 *  1. TOKENS NEVER EXPIRE
 *     Tokens have no expiration time - a stolen token is valid forever.
 *     An attacker who intercepts a token can use it indefinitely.
 *
 *  2. NO ROTATION
 *     The token is never regenerated during the session.
 *
 *  3. IN-MEMORY STORAGE
 *     A server restart invalidates all tokens (unintentional DoS).
 *     In a cluster, tokens are not shared between instances.
 *
 * ====================================================================================
 *  CORRECT SOLUTION:
 *
 *  Use JWT (JSON Web Token) with:
 *  - "exp" (expiration time) field with short duration (e.g., 15 minutes)
 *  - Refresh token with longer duration stored in HttpOnly cookie
 *  - Signature with periodically rotated secret key
 *
 *  Or use Spring Session with Redis to share sessions across cluster nodes.
 * ====================================================================================
 */
@Component
public class TokenStore {

    /**
     * Token -> username mapping.
     * [VULN A07:2025] Tokens have no expiration!
     */
    private final Map<String, String> tokenToUsername = new ConcurrentHashMap<>();

    /**
     * Generates a new token for the user.
     * WARNING: The generated token has no expiration.
     */
    public String generateToken(String username) {
        String token = UUID.randomUUID().toString();
        tokenToUsername.put(token, username);
        return token;
    }

    /**
     * Retrieves the username associated with the token.
     */
    public Optional<String> getUsernameForToken(String token) {
        return Optional.ofNullable(tokenToUsername.get(token));
    }

    /**
     * Invalidates a token (logout).
     */
    public void invalidate(String token) {
        tokenToUsername.remove(token);
    }

    /**
     * Checks if a token is valid.
     */
    public boolean isValid(String token) {
        return token != null && tokenToUsername.containsKey(token);
    }
}
