package it.unicas.spring.owasp.dto;

import it.unicas.spring.owasp.model.Role;

/**
 * DTO (Data Transfer Object) for registration requests.
 * 
 * ============================================================================
 *  WARNING: VULNERABILITY A07 - Identification and Authentication Failures
 * ============================================================================
 *  The 'role' field is controlled by the CLIENT!
 *  An attacker can send {"role": "ADMIN"} to self-promote to administrator.
 *
 *  SOLUTION: Never accept role from client. Always assign Role.USER by default
 *  and handle promotions through admin-only endpoints.
 * ============================================================================
 */
public class RegisterRequest {
    
    private String username;
    private String password;
    private String email;
    
    /**
     * [VULN A07:2025] The role is specified by the client!
     * A malicious user can self-register as ADMIN.
     */
    private Role role;

    public RegisterRequest() {}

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
