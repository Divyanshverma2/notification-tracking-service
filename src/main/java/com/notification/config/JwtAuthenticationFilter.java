package com.notification.config;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final SecretKey signingKey;

    public JwtAuthenticationFilter(@Value("${app.jwt.secret}") String base64Secret) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        SecurityContextHolder.clearContext();
        if (request.getServletPath().startsWith("/actuator")) {
            chain.doFilter(request, response);
            return;
        }
        String auth = request.getHeader("Authorization");
        if (auth == null || auth.isBlank()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }
        int separator = auth.indexOf(' ');
        if (separator <= 0 || !"Bearer".equalsIgnoreCase(auth.substring(0, separator).trim())) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }
        String token = auth.substring(separator + 1).trim();
        if (token.isEmpty()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }
        Claims claims;
        try {
            claims = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT");
            return;
        }
        String role = extractRole(claims);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                claims.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
        chain.doFilter(request, response);
    }

    private String extractRole(Claims claims) {
        Object role = claims.get("role");
        if (role != null) {
            return normalizeRole(role);
        }

        Object roles = claims.get("roles");
        if (roles instanceof Collection<?> list) {
            for (Object value : list) {
                if (value != null) {
                    return normalizeRole(value);
                }
            }
        } else if (roles != null) {
            return normalizeRole(roles);
        }
        return "CITIZEN";
    }

    private String normalizeRole(Object value) {
        String role = value.toString().trim();
        if (role.isEmpty()) {
            return "CITIZEN";
        }
        if (role.toUpperCase(Locale.ROOT).startsWith("ROLE_")) {
            role = role.substring(5);
        }
        return role.toUpperCase(Locale.ROOT);
    }
}
