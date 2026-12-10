package com.taskflow.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SecurityUtilsTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void isAuthenticated_NullOrAnonymous_ReturnsFalse() {
        assertFalse(SecurityUtils.isAuthenticated(null));
        AnonymousAuthenticationToken anon = new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))
        );
        assertFalse(SecurityUtils.isAuthenticated(anon));
    }

    @Test
    void requireAuthenticatedEmail_Unauthenticated_Throws401() {
        SecurityContextHolder.clearContext();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, SecurityUtils::requireAuthenticatedEmail);
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void requireAuthenticatedEmail_Authenticated_ReturnsEmail() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice@taskflow.com", "pw", List.of())
        );
        assertEquals("alice@taskflow.com", SecurityUtils.requireAuthenticatedEmail());
    }
}
