// common/security/JwtAuthenticationFilter.java
package com.whitelilly.sanjeevani.common.security;

import com.whitelilly.sanjeevani.modules.user.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserService userService;

    // List of public endpoints that don't require authentication
    private static final List<String> PUBLIC_ENDPOINTS = List.of(
            "/api/auth/",
            "/health",
            "/test-db",
            "/api/data-status",
            "/api/debug/auth"
    );

    private boolean isPublicEndpoint(String requestUri) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(requestUri::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Handle CORS preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        final String requestUri = request.getRequestURI();

        log.debug("Processing request to: {}", requestUri);

        // Skip authentication for public endpoints
        if (isPublicEndpoint(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("No Bearer token found for protected endpoint: {}", requestUri);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String jwt = authHeader.substring(7);
            final String userEmail = jwtService.getEmailFromToken(jwt);

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                var user = userService.findByEmail(userEmail);
                if (jwtService.validateToken(jwt)) {
                    // Create authority with ROLE_ prefix (Spring Security requirement)
                    String role = "ROLE_" + user.getRole().name();
                    var authorities = Collections.singletonList(new SimpleGrantedAuthority(role));

                    var authToken = new UsernamePasswordAuthenticationToken(
                            user.getId(), // Using user ID as principal
                            null,
                            authorities
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("Authenticated user: {} with role: {}", userEmail, role);
                }
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication for URI: {}. Error: {}", requestUri, e.getMessage());
            // Continue with the filter chain even if authentication fails
            // The request will be rejected later if it requires authentication
        }

        filterChain.doFilter(request, response);
    }
}