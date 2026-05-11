package it.unicas.spring.owasp.model;

import jakarta.persistence.*;

/**
 * User Entity for the library system.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A02 - Cryptographic Failures
 * ============================================================================
 *  The 'password' field stores MD5 hashes, which is a BROKEN algorithm because:
 *  1. It is too fast - allows brute-force attacks at billions of hashes/second
 *  2. It does not use salt - rainbow table attacks are possible
 *  3. There are public databases with billions of pre-computed MD5 hashes
 *
 *  SOLUTION: Use BCrypt, Argon2, or PBKDF2 with random salt.
 * ============================================================================
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    /**
     * [VULN A02:2025] Password stored as MD5 hash without salt.
     * An attacker can use rainbow tables to decrypt passwords.
     */
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String email;

    // =========================================================================
    // CONSTRUCTORS
    // =========================================================================
    
    public User() {}

    public User(String username, String password, String email, Role role) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
    }

    // =========================================================================
    // GETTERS AND SETTERS
    // =========================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
