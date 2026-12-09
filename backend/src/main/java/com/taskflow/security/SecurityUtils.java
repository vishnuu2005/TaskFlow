package com.taskflow.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

/**
 * Utility helpers for safely resolving the currently authenticated user.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Checks whether an Authentication instance represents a real, non-anonymous user.
     */
    public static boolean isAuthenticated(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return false;
        }
        String name = auth.getName();
        return name != null && !name.isBlank() && !"anonymousUser".equals(auth.getPrincipal()) && !"anonymousUser".equals(name);
    }

    /**
     * Returns the authenticated user's email or throws HTTP 401.
     */
    public static String requireAuthenticatedEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!isAuthenticated(auth)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return auth.getName();
    }
}
