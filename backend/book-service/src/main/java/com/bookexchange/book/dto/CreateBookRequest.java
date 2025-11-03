package com.bookexchange.book.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.*;

public record CreateBookRequest(
        @NotBlank @Size(max = 255) String title,
        @Size(max = 255) String author,
        @Size(max = 32) String isbn,

        // Accept either "condition" or "bookCondition"
        @Pattern(regexp = "NEW|GOOD|FAIR|POOR", message = "condition must be NEW|GOOD|FAIR|POOR")
        @JsonAlias("bookCondition")
        String condition,

        // Accept either "value" or "bookValue"
        @NotNull @Min(1) @Max(4)
        @JsonAlias("bookValue")
        Integer value,

        @Size(max = 4000) String description
) {}
