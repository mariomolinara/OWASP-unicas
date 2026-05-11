package it.unicas.spring.owasp.security;

import it.unicas.spring.owasp.model.User;
import it.unicas.spring.owasp.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filter for custom token-based authentication.
 * 
 * Reads the token from the "X-Auth-Token" header and, if valid,
 * sets the user in the Spring SecurityContext.
 */
public class TokenAuthFilter extends OncePerRequestFilter {

    private final TokenStore tokenStore;
    private final UserRepository userRepository;

    public TokenAuthFilter(TokenStore tokenStore, UserRepository userRepository) {
        this.tokenStore = tokenStore;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String token = request.getHeader("X-Auth-Token");

        if (token != null && tokenStore.isValid(token)) {
            tokenStore.getUsernameForToken(token).ifPresent(username -> {
                userRepository.findByUsername(username).ifPresent(user -> {
                    setAuthentication(user);
                });
            });
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Sets the authenticated user in the SecurityContext.
     */
    private void setAuthentication(User user) {
        var authorities = List.of(
            new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
        
        var authentication = new UsernamePasswordAuthenticationToken(
            user,           // principal
            null,           // credentials (not needed after authentication)
            authorities     // roles
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
