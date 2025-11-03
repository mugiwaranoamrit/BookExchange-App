package com.bookexchange.book.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "books")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="owner_id", nullable = false)
    private String ownerId; // Keycloak sub

    @Column(nullable = false)
    private String title;

    private String author;
    private String isbn;

    @Column(name="book_condition")
    private String condition; // NEW/GOOD/FAIR/POOR (simple string for now)

    @Column(name="book_value", nullable = false)
    private Integer value; // 1..4

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name="cover_path")
    private String coverPath;

    @Column(name="created_at", updatable = false, insertable = false)
    private Instant createdAt;

    @Column(name="updated_at", updatable = false, insertable = false)
    private Instant updatedAt;
}
