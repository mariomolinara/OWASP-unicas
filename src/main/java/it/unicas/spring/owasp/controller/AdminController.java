package it.unicas.spring.owasp.controller;

import it.unicas.spring.owasp.model.Loan;
import it.unicas.spring.owasp.model.User;
import it.unicas.spring.owasp.service.LoanService;
import it.unicas.spring.owasp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for administrative operations.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A01 - Broken Access Control (CRITICAL!)
 * ============================================================================
 *
 *  CRITICAL PROBLEM:
 *  This controller handles ADMIN operations but is accessible to EVERYONE!
 *
 *  In SecurityConfig:
 *    .requestMatchers("/api/admin/**").permitAll()
 *
 *  This means that ANYONE, even without login, can:
 *  - See the complete list of users (with password hashes!)
 *  - Delete any user
 *  - View all loans
 *
 *  WARNING: VULNERABILITY A02 - Cryptographic Failures
 * ============================================================================
 *
 *  The GET /api/admin/users endpoint returns MD5 password hashes!
 *  With a site like crackstation.net they can be cracked in seconds.
 *
 * ============================================================================
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private LoanService loanService;

    /**
     * ========================================================================
     *  EXTREMELY VULNERABLE ENDPOINT
     * ========================================================================
     *
     *  [VULN A01:2025] Accessible WITHOUT authentication!
     *  Anyone can call: curl http://localhost:8080/api/admin/users
     *
     *  [VULN A02:2025] Exposes MD5 password hashes!
     *  The JSON response includes the "password" field for each user.
     *
     *  LETHAL COMBINATION:
     *  1. Attacker calls /api/admin/users without login
     *  2. Gets usernames and MD5 hashes of all users
     *  3. Uses crackstation.net to crack passwords
     *  4. Logs in as admin with stolen credentials
     *
     *  ATTACK EXAMPLE:
     *  $ curl http://localhost:8080/api/admin/users
     *  [{"id":1,"username":"admin","password":"0192023a7bbd73250516f069df18b500",...}]
     *
     *  Hash "0192023a7bbd73250516f069df18b500" on crackstation.net ->
     *  Plaintext password: "admin123"
     *
     * ========================================================================
     */
    @GetMapping("/users")
    public List<User> getAllUsers() {
        // [VULN A01 + A02] No access control + exposes password hashes
        return userService.findAll();
    }

    /**
     * Get a single user by ID.
     * 
     * [VULN A01:2025] Accessible without authentication
     * [VULN A02:2025] Exposes password hash
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * ========================================================================
     *  EXTREMELY VULNERABLE ENDPOINT
     * ========================================================================
     *
     *  [VULN A01:2025] Anyone can delete any user!
     *
     *  An attacker can delete the admin user:
     *  $ curl -X DELETE http://localhost:8080/api/admin/users/1
     *
     *  Result: system compromised, no administrator!
     *
     * ========================================================================
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        // [VULN A01:2025] No authentication check!
        if (userService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        userService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "User deleted with ID: " + id));
    }

    /**
     * Get all loans in the system.
     * 
     * [VULN A01:2025] Accessible without authentication
     */
    @GetMapping("/loans")
    public List<Loan> getAllLoans() {
        return loanService.findAll();
    }

    /**
     * Get only active loans.
     * 
     * [VULN A01:2025] Accessible without authentication
     */
    @GetMapping("/loans/active")
    public List<Loan> getActiveLoans() {
        return loanService.findActiveLoans();
    }
}
