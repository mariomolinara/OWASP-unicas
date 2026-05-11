package it.unicas.spring.owasp.service;

import it.unicas.spring.owasp.model.Role;
import it.unicas.spring.owasp.model.User;
import it.unicas.spring.owasp.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service for user management.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A09 - Security Logging and Monitoring Failures
 * ============================================================================
 *
 *  LOGGING PROBLEMS:
 *
 *  1. PLAINTEXT PASSWORDS IN LOGS
 *     The password is logged with every registration and login.
 *     Anyone with access to log files can read passwords!
 *
 *  2. SENSITIVE DATA EXPOSED
 *     Username, email, and role are logged without masking.
 *
 *  3. MISSING ALERTS
 *     There are no alarms for multiple failed login attempts
 *     (possible brute-force attack in progress).
 *
 * ============================================================================
 *  CORRECT SOLUTION:
 *
 *  - NEVER log passwords, tokens, or sensitive data
 *  - Mask emails: m***@example.com
 *  - Implement rate limiting and alerts on failed logins
 *  - Use structured logs (JSON) for easy SIEM analysis
 * ============================================================================
 */
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Registers a new user in the system.
     * 
     * [VULN A09:2025] Password is written in PLAINTEXT to logs!
     * [VULN A07:2025] Role is accepted from client without validation.
     */
    public User register(String username, String password, String email, Role role) {
        // =====================================================================
        //  [VULN A09:2025] PLAINTEXT PASSWORD IN LOGS!
        //
        //  If an attacker accesses logs (e.g., via /actuator/logfile
        //  or server compromise), they get ALL passwords!
        // =====================================================================
        log.info("================================================================");
        log.info(" NEW USER REGISTRATION");
        log.info("================================================================");
        log.info(" Username: {}", username);
        log.info(" Password: {}", password);  // WARNING: NEVER DO THIS!
        log.info(" Email:    {}", email);
        log.info(" Role:     {}", role);
        log.info("================================================================");

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password)); // MD5 hash [VULN A02:2025]
        user.setEmail(email);
        user.setRole(role != null ? role : Role.USER);
        
        return userRepository.save(user);
    }

    /**
     * Authenticates a user with username and password.
     * 
     * [VULN A09:2025] Every login attempt is logged with the password!
     * [VULN A07:2025] No rate limiting - brute-force attack possible.
     */
    public Optional<User> authenticate(String username, String password) {
        // =====================================================================
        //  [VULN A09:2025] PLAINTEXT PASSWORD IN LOGS!
        // =====================================================================
        log.info("================================================================");
        log.info(" LOGIN ATTEMPT");
        log.info("================================================================");
        log.info(" Username: {}", username);
        log.info(" Password: {}", password);  // WARNING: NEVER DO THIS!
        log.info("================================================================");

        Optional<User> userOpt = userRepository.findByUsername(username)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()));

        if (userOpt.isEmpty()) {
            // [VULN A09:2025] Number of failed attempts is not tracked
            // An attacker can brute-force without being blocked
            log.warn("LOGIN FAILED for username: {}", username);
        } else {
            log.info("LOGIN SUCCESSFUL for username: {}", username);
        }

        return userOpt;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void deleteById(Long id) {
        log.info("Deleting user with ID: {}", id);
        userRepository.deleteById(id);
    }
}

