package com.bookexchange.book.service;

import com.bookexchange.book.dto.BookDraft;
import org.springframework.web.multipart.MultipartFile;

public interface OcrService {
    BookDraft extract(MultipartFile image);
}
