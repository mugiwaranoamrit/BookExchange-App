package com.bookexchange.book.dto;

public record BookResponse(
        Long id,
        String ownerId,
        String title,
        String author,
        String isbn,
        String condition,
        Integer value,
        String description,
        String coverUrl
) {}
