package it.unicas.spring.owasp.security;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * ============================================================================
 *  WARNING: VULNERABILITY A02 - Cryptographic Failures
 *  Intentionally INSECURE PasswordEncoder for educational purposes
 * ============================================================================
 *
 *  PROBLEMS WITH MD5 AS A PASSWORD HASHING ALGORITHM:
 *
 *  1. EXCESSIVE SPEED
 *     MD5 can compute billions of hashes per second on modern GPUs.
 *     A brute-force attack can test millions of passwords per second.
 *
 *  2. NO SALT
 *     Identical passwords produce identical hashes.
 *     If two users have "password123", they have the SAME hash.
 *     This enables pre-computed "rainbow table" attacks.
 *
 *  3. EXISTING RAINBOW TABLES
 *     Public databases exist with billions of pre-computed MD5 hashes:
 *     - https://crackstation.net
 *     - https://md5decrypt.net
 *     Common hashes are decrypted INSTANTLY.
 *
 *  4. COLLISIONS FOUND
 *     MD5 has had known collisions since 2004, it is deprecated for any
 *     cryptographic use.
 *
 * ============================================================================
 *  CORRECT SOLUTION:
 *
 *  Use BCryptPasswordEncoder (Spring Security default):
 *
 *    @Bean
 *    public PasswordEncoder passwordEncoder() {
 *        return new BCryptPasswordEncoder();
 *    }
 *
 *  BCrypt:
 *  - Is SLOW by design (configurable work factor)
 *  - Includes automatic random SALT in every hash
 *  - Every hash is unique even for identical passwords
 * ============================================================================
 */
public class Md5PasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        try {
            // WARNING: MD5 is INSECURE - use BCrypt in production!
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(rawPassword.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 not available", e);
        }
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return encode(rawPassword).equalsIgnoreCase(encodedPassword);
    }
}
