package com.campus.workshop.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Every /api request needs a valid JWT.
 * Reading workshops (GET) is allowed for any logged-in user;
 * creating, updating and deleting needs the ADMIN role.
 * The seat reserve/release calls are used by the Registration Service on behalf of a student.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        if ("OPTIONS".equalsIgnoreCase(method) || !path.startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Please log in to continue");
            return;
        }

        Claims claims;
        try {
            claims = jwtUtil.parse(header.substring(7));
        } catch (JwtException | IllegalArgumentException e) {
            reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Session expired or invalid. Please log in again");
            return;
        }

        String role = claims.get("role", String.class);
        boolean readOnly = "GET".equalsIgnoreCase(method);
        boolean seatCall = path.endsWith("/reserve") || path.endsWith("/release");
        if (!readOnly && !seatCall && !"ADMIN".equals(role)) {
            reject(response, HttpServletResponse.SC_FORBIDDEN, "Only admins can manage workshops");
            return;
        }

        request.setAttribute("userId", ((Number) claims.get("userId")).longValue());
        request.setAttribute("role", role);
        chain.doFilter(request, response);
    }

    private void reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
