package com.driveease.vehicle.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        // No token was provided
        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        // Remove Bearer prefix
        String token = authorizationHeader.substring(7).trim();

        try {

            // Validate JWT
            if (!jwtUtil.isTokenValid(token)) {

                rejectRequest(response);
                return;
            }

            // Extract user information
            Long userId = jwtUtil.extractUserId(token);

            String role = jwtUtil.extractRole(token);

            // Check JWT claims
            if (userId == null ||
                    role == null ||
                    role.isBlank()) {

                rejectRequest(response);
                return;
            }

            // Normalize role
            // ADMIN -> ROLE_ADMIN
            // ROLE_ADMIN -> ROLE_ADMIN
            String normalizedRole = role.trim().toUpperCase();

            if (normalizedRole.startsWith("ROLE_")) {

                normalizedRole =
                        normalizedRole.substring(5);
            }

            // Create Spring Security authority
            SimpleGrantedAuthority authority =
                    new SimpleGrantedAuthority(
                            "ROLE_" + normalizedRole
                    );

            // Create authenticated user
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            String.valueOf(userId),
                            null,
                            List.of(authority)
                    );

            // Store authentication
            SecurityContextHolder
                    .getContext()
                    .setAuthentication(authentication);

        } catch (Exception e) {

            SecurityContextHolder.clearContext();

            rejectRequest(response);

            return;
        }

        // Continue request
        filterChain.doFilter(request, response);
    }

    // Return 401 for invalid token
    private void rejectRequest(
            HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        response.setStatus(
                HttpServletResponse.SC_UNAUTHORIZED
        );

        response.setContentType("application/json");

        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"error\":\"Invalid or expired JWT token\"}"
        );
    }
}