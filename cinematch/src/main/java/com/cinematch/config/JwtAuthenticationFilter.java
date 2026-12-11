
package com.cinematch.config;

import com.cinematch.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        System.out.println("\n========== JWT FILTER ==========");
        System.out.println("Request: " + request.getRequestURI());
        System.out.println("Method: " + request.getMethod());

        try {

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {

                System.out.println("JWT token not found");

                filterChain.doFilter(request, response);
                return;
            }

            String token = authHeader.substring(7);

            if (jwtService.isTokenValid(token)
                    && SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                String email = jwtService.extractEmail(token);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                Collections.emptyList()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                System.out.println("JWT AUTHENTICATION SUCCESSFUL");
                System.out.println("User: " + email);
                System.out.println("Authenticated: " +
                        SecurityContextHolder.getContext()
                                .getAuthentication().isAuthenticated());

            } else {

                System.out.println("JWT INVALID OR ALREADY AUTHENTICATED");
            }

        } catch (Exception e) {

            System.out.println("JWT ERROR: " + e.getMessage());

            SecurityContextHolder.clearContext();
        }

        System.out.println("Passing request to next security filter");

        filterChain.doFilter(request, response);
    }
}
