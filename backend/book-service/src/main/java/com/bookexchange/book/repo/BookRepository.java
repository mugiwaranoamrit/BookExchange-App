package com.bookexchange.book.repo;

import com.bookexchange.book.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    Page<Book> findByOwnerId(String ownerId, Pageable pageable);

    @Query("""
    SELECT b FROM Book b
     WHERE (:q IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%'))
            OR LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%'))
            OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :q, '%')))
       AND (:v1 IS NULL OR b.value = :v1
            OR :v2 IS NULL OR b.value = :v2
            OR :v3 IS NULL OR b.value = :v3
            OR :v4 IS NULL OR b.value = :v4)
  """)
    Page<Book> search(
            @Param("q") String q,
            @Param("v1") Integer v1,
            @Param("v2") Integer v2,
            @Param("v3") Integer v3,
            @Param("v4") Integer v4,
            Pageable pageable
    );
}
