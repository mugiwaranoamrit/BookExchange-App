package com.bookexchange.user.util;

public final class Sanitize {
    private Sanitize() {}
    public static String stripMediaPrefix(String s) {
        if (s == null) return null;
        String out = s.trim();
        if (out.toLowerCase().startsWith("/media/")) out = out.substring(7);
        while (out.startsWith("/")) out = out.substring(1);
        return out;
    }
}
