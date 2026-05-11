package it.unicas.spring.owasp.security;

import it.unicas.spring.owasp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * ============================================================================
 *  WARNING: INTENTIONALLY VULNERABLE SECURITY CONFIGURATION
 *  For educational purposes only - DO NOT USE IN PRODUCTION!
 * ============================================================================
 *
 *  VULNERABILITIES PRESENT:
 *
 *  [A01:2025] BROKEN ACCESS CONTROL
 *        - /api/admin/** endpoints accessible WITHOUT authentication
 *        - Missing role-based protection
 *
 *  [A05:2025] SECURITY MISCONFIGURATION
 *        - CSRF protection globally disabled
 *        - Frame options disabled (clickjacking possible)
 *        - H2 console publicly exposed
 *        - Actuator endpoints exposed without protection
 *
 * ============================================================================
 *  CORRECT SOLUTION:
 *
 *  .authorizeHttpRequests(auth -> auth
 *      .requestMatchers("/api/auth/**").permitAll()
 *      .requestMatchers("/api/admin/**").hasRole("ADMIN")
 *      .requestMatchers("/api/books/**").hasAnyRole("USER", "ADMIN")
 *      .requestMatchers("/actuator/**").hasRole("ADMIN")
 *      .anyRequest().authenticated()
 *  )
 *  .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))  // Only for REST API
 *  .headers(headers -> headers.frameOptions().deny())      // Anti-clickjacking
 * ============================================================================
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private TokenStore tokenStore;

    @Autowired
    private UserRepository userRepository;

    /**
     * Creates the filter for token-based authentication.
     */
    @Bean
    public TokenAuthFilter tokenAuthFilter() {
        return new TokenAuthFilter(tokenStore, userRepository);
    }

    /**
     * [VULN A02:2025] Uses MD5 instead of BCrypt/Argon2.
     * MD5 is cryptographically broken and unsuitable for passwords.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // VULNERABLE: MD5 without salt
        return new Md5PasswordEncoder();
        
        // SECURE: BCrypt with automatic salt
        // return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // =================================================================
            // [VULN A05:2025] CSRF completely disabled
            // =================================================================
            // PROBLEM: Allows Cross-Site Request Forgery attacks.
            // A malicious website can trick an authenticated user into
            // performing unwanted actions (e.g., transfer money, change email).
            //
            // SOLUTION: Enable CSRF for web forms, disable only for
            // stateless REST APIs that use tokens in headers.
            .csrf(csrf -> csrf.disable())

            // =================================================================
            // [VULN A05:2025] Frame options disabled
            // =================================================================
            // PROBLEM: Allows Clickjacking attacks.
            // The app can be loaded in a hidden iframe and users
            // can click on invisible overlaid elements.
            //
            // SOLUTION: .frameOptions(frame -> frame.deny())
            .headers(headers -> headers
                .frameOptions(frame -> frame.disable())
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // =================================================================
            // [VULN A01:2025] ACCESS CONTROL COMPLETELY BROKEN
            // =================================================================
            .authorizeHttpRequests(auth -> auth
                // H2 console accessible to everyone [VULN A05:2025]
                .requestMatchers("/h2-console/**").permitAll()
                
                // [VULN A01:2025] ADMIN endpoints accessible WITHOUT login!
                // Anyone can call /api/admin/users and see all users
                .requestMatchers("/api/admin/**").permitAll()
                
                // [VULN A05:2025] Actuator publicly exposed
                // /actuator/env reveals environment variables and secrets
                // /actuator/heapdump may contain passwords in memory!
                .requestMatchers("/actuator/**").permitAll()
                
                // [VULN A01:2025] EVERYTHING is public!
                // No resource requires authentication
                .anyRequest().permitAll()
            )

            .addFilterBefore(tokenAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

