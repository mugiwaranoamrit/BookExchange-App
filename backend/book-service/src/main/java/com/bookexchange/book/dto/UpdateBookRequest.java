package com.bookexchange.book.dto;

import jakarta.validation.constraints.*;

public record UpdateBookRequest(
        @Size(max=255) String title,
        @Size(max=255) String author,
        @Size(max=32) String isbn,
        @Pattern(regexp="NEW|GOOD|FAIR|POOR", message="condition must be NEW|GOOD|FAIR|POOR")
        String condition,
        @Min(1) @Max(4) Integer value,
        @Size(max=4000) String description
) {}
