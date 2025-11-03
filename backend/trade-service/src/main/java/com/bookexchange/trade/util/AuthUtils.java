package com.bookexchange.trade.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class AuthUtils {
    private AuthUtils() {}
    public static String currentUserId() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null) return null;
        if (a instanceof JwtAuthenticationToken j) {
            String sub = j.getToken().getClaimAsString("sub");
            if (sub != null && !sub.isBlank()) return sub;
        }
        return a.getName();
    }

    public static boolean hasRole(String role) {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a != null && a.getAuthorities().stream()
                .anyMatch(ga -> ga.getAuthority().equals("ROLE_" + role));
    }

    public static String currentToken() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null) return null;
        Object credentials = a.getCredentials();
        return (credentials instanceof String s && !s.isBlank()) ? s : null;
    }
}
