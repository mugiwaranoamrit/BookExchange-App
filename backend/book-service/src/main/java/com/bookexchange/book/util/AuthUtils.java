package com.bookexchange.book.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public final class AuthUtils {
    private AuthUtils() {}

    public static String currentUserId() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null) return null;
        Object p = a.getPrincipal();
        if (p instanceof Jwt j) {
            return j.getClaimAsString("sub");
        }
        return null;
    }

    public static boolean hasRole(String role) {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null) return false;
        return a.getAuthorities().stream().anyMatch(ga -> ga.getAuthority().equals("ROLE_" + role) || ga.getAuthority().equals(role));
    }
}
