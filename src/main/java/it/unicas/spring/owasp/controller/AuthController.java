package it.unicas.spring.owasp.controller;

import it.unicas.spring.owasp.dto.LoginRequest;
import it.unicas.spring.owasp.dto.LoginResponse;
import it.unicas.spring.owasp.dto.RegisterRequest;
import it.unicas.spring.owasp.model.Role;
import it.unicas.spring.owasp.model.User;
import it.unicas.spring.owasp.security.TokenStore;
import it.unicas.spring.owasp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for authentication and registration.
 * 
 * ============================================================================
 *  VULNERABILITIES PRESENT IN THIS CONTROLLER
 * ============================================================================
 *
 *  [A02:2025] Cryptographic Failures
 *        - Registration response includes MD5 password hash
 *
 *  [A07:2025] Identification and Authentication Failures
 *        - Hardcoded backdoor with credentials "superadmin/password"
 *        - No rate limiting on login attempts
 *        - No password complexity validation
 *        - Role accepted from client without validation
 *
 *  [A09:2025] Security Logging and Monitoring Failures
 *        - Passwords logged in plaintext (see UserService)
 *
 * ============================================================================
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private TokenStore tokenStore;

    /**
     * ========================================================================
     *  LOGIN ENDPOINT
     * ========================================================================
     *
     *  [VULN A07:2025] HARDCODED BACKDOOR
     *  There is a "secret" credential in the source code!
     *  Username: superadmin
     *  Password: password
     *
     *  Anyone who reads the code can access as admin.
     *  This pattern is EXTREMELY DANGEROUS because:
     *  - The code might end up in public repositories
     *  - Compiled code can be decompiled
     *  - Penetration testers ALWAYS look for hardcoded backdoors
     *
     *  [VULN A07:2025] NO RATE LIMITING
     *  An attacker can try millions of passwords without being blocked.
     *
     * ========================================================================
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        
        // =====================================================================
        //  [VULN A07:2025] HARDCODED BACKDOOR!
        //
        //  These credentials are visible to anyone reading the code!
        //  In a pentest, this is a CRITICAL finding.
        // =====================================================================
        if ("superadmin".equals(request.getUsername()) 
                && "password".equals(request.getPassword())) {
            
            log.warn("================================================================");
            log.warn(" WARNING: ACCESS VIA HARDCODED BACKDOOR!");
            log.warn(" Username: superadmin");
            log.warn(" This access is NOT tracked in the database!");
            log.warn("================================================================");
            
            String token = tokenStore.generateToken("superadmin");
            return ResponseEntity.ok(new LoginResponse(token, "superadmin", "ADMIN"));
        }

        // Normal login
        return userService.authenticate(request.getUsername(), request.getPassword())
                .map(user -> {
                    String token = tokenStore.generateToken(user.getUsername());
                    return ResponseEntity.ok(new LoginResponse(
                        token, 
                        user.getUsername(), 
                        user.getRole().name()
                    ));
                })
                .orElseGet(() -> {
                    // [VULN A07:2025] No counting of failed attempts
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(new LoginResponse(null, null, null));
                });
    }

    /**
     * ========================================================================
     *  REGISTRATION ENDPOINT
     * ========================================================================
     *
     *  [VULN A07:2025] ROLE IS CONTROLLED BY CLIENT!
     *  A malicious user can self-register as ADMIN:
     *
     *  curl -X POST http://localhost:8080/api/auth/register \
     *    -H "Content-Type: application/json" \
     *    -d '{"username":"hacker","password":"x","role":"ADMIN"}'
     *
     *  [VULN A07:2025] NO PASSWORD COMPLEXITY VALIDATION
     *  - No minimum length
     *  - No complexity required
     *  - Password "a" is accepted!
     *
     *  [VULN A02:2025] MD5 HASH IS IN THE RESPONSE!
     *  The JSON response includes the "password" field with the MD5 hash.
     *  This facilitates offline attacks with rainbow tables.
     *
     * ========================================================================
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        
        // Check if username already exists
        if (userService.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Username already in use: " + request.getUsername()
            ));
        }

        // [VULN A07:2025] Role is accepted directly from client!
        // An attacker can send {"role": "ADMIN"} and become admin
        Role role = request.getRole() != null ? request.getRole() : Role.USER;

        User user = userService.register(
                request.getUsername(),
                request.getPassword(),
                request.getEmail(),
                role  // WARNING: Client-controlled role!
        );

        // [VULN A02:2025] Response includes MD5 password hash!
        // The User object is serialized with ALL fields, including password
        return ResponseEntity.ok(user);
    }

    /**
     * Logout: invalidates the current token.
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        if (token != null) {
            tokenStore.invalidate(token);
            return ResponseEntity.ok(Map.of("message", "Logout successful"));
        }
        return ResponseEntity.ok(Map.of("message", "No token to invalidate"));
    }
}

