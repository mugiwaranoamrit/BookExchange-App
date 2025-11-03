package com.bookexchange.book.service;

import com.bookexchange.book.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface BookService {
    BookResponse create(CreateBookRequest req);
    BookResponse get(Long id);
    Page<BookResponse> search(String q, Integer[] values, Pageable pageable);
    Page<BookResponse> mine(Pageable pageable);
    BookResponse update(Long id, UpdateBookRequest req);
    BookResponse setCover(Long id, MultipartFile file);

    Page<BookResponse> searchAdmin(String q, Integer[] values, String ownerId, Pageable pageable);
    void adminDelete(Long id);
    void delete(Long id);

}
