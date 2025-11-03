package com.bookexchange.book.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookDraft {
    private String title;
    private String author;
    private String isbn;
    private String notes; // raw OCR hints / diagnostics
}
