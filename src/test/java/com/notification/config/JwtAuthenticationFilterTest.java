package com.notification.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

class JwtAuthenticationFilterTest {
    private static final String SECRET =
            "dXBncmlldmFuY2UtZ2F0ZXdheS1zZWNyZXQta2V5LW11c3QtYmUtYXQtbGVhc3QtMzItYnl0ZXM=";

    @Test
    void acceptsBearerTokenAndNormalizesPrefixedRole() throws Exception {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
        String token = Jwts.builder()
                .subject("officer@example.com")
                .claim("roles", List.of("ROLE_OFFICER"))
                .signWith(key)
                .compact();

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/v1/notifications");
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        var authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        assertEquals(List.of(new SimpleGrantedAuthority("ROLE_OFFICER")), authorities);
    }

    @Test
    void rejectsMissingAuthorizationHeader() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(SECRET);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/api/v1/notifications");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(401, response.getStatus());
    }
}
