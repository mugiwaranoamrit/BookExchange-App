package com.bookexchange.user.support;

public final class Exceptions {
    private Exceptions() {}
    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String m) { super(m); }
    }
    public static class ConflictException extends RuntimeException {
        public ConflictException(String m) { super(m); }
    }
    public static class BadRequestException extends RuntimeException {
        public BadRequestException(String m) { super(m); }
    }
}
