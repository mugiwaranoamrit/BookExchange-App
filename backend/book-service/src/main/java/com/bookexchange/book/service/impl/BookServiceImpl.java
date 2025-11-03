package com.bookexchange.book.service.impl;

import com.bookexchange.book.dto.*;
import com.bookexchange.book.exception.ForbiddenException;
import com.bookexchange.book.exception.NotFoundException;
import com.bookexchange.book.mapper.BookMapper;
import com.bookexchange.book.model.Book;
import com.bookexchange.book.repo.BookRepository;
import com.bookexchange.book.service.BookService;
import com.bookexchange.book.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository repo;
    private final BookMapper mapper;

    @Value("${app.media.root:./uploads}")
    private String mediaRoot;

    @Value("${app.media.books-dir:books}")
    private String booksDir;

    @Override
    public BookResponse create(CreateBookRequest req) {
        String uid = ensureUser();
        Book b = Book.builder()
                .ownerId(uid)
                .title(req.title().trim())
                .author(trim(req.author()))
                .isbn(trim(req.isbn()))
                .condition(trim(req.condition()))
                .value(req.value())
                .description(trim(req.description()))
                .build();
        b = repo.save(b);
        return mapper.toResponse(b);
    }

    @Override
    public BookResponse get(Long id) {
        Book b = repo.findById(id).orElseThrow(() -> new NotFoundException("Book not found"));
        return mapper.toResponse(b);
    }

    @Override
    public Page<BookResponse> search(String q, Integer[] values, Pageable pageable) {
        Integer v1 = v(values,0), v2 = v(values,1), v3 = v(values,2), v4 = v(values,3);
        Page<Book> page = repo.search(emptyToNull(q), v1, v2, v3, v4, pageable);
        return page.map(mapper::toResponse);
    }

    @Override
    public Page<BookResponse> mine(Pageable pageable) {
        String uid = ensureUser();
        return repo.findByOwnerId(uid, pageable).map(mapper::toResponse);
    }

    @Override
    public BookResponse update(Long id, UpdateBookRequest req) {
        Book b = repo.findById(id).orElseThrow(() -> new NotFoundException("Book not found"));
        ensureOwner(b.getOwnerId());

        if (req.title() != null && !req.title().isBlank()) b.setTitle(req.title().trim());
        if (req.author() != null) b.setAuthor(req.author());
        if (req.isbn() != null) b.setIsbn(req.isbn());
        if (req.description() != null) b.setDescription(req.description());

        if (req.condition() != null && !req.condition().isBlank()) {
            b.setCondition(req.condition().trim().toUpperCase());
        }
        if (req.value() != null) {
            int v = Math.max(1, Math.min(4, req.value()));
            b.setValue(v);
        }

        b = repo.save(b);
        return mapper.toResponse(b);
    }


    @Override
    public BookResponse setCover(Long id, MultipartFile file) {
        Book b = repo.findById(id).orElseThrow(() -> new NotFoundException("Book not found"));
        ensureOwner(b.getOwnerId());

        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File required");
        String ct = Objects.requireNonNullElse(file.getContentType(), "");
        if (!ct.startsWith("image/")) throw new IllegalArgumentException("Only image files accepted");

        String ext = guessExt(file.getOriginalFilename(), ct);
        Path root = Path.of(mediaRoot).toAbsolutePath().normalize();
        Path dir = root.resolve(booksDir).normalize();
        try {
            Files.createDirectories(dir);
            Path out = dir.resolve(id + "." + ext).normalize();
            file.transferTo(out.toFile());
            b.setCoverPath(booksDir + "/" + out.getFileName());
            b = repo.save(b);
            return mapper.toResponse(b);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    // --- helpers

    private String ensureUser() {
        String uid = AuthUtils.currentUserId();
        if (uid == null) throw new ForbiddenException("Not authenticated");
        return uid;
    }

    private void ensureOwner(String ownerId) {
        String uid = ensureUser();
        boolean isAdmin = AuthUtils.hasRole("ADMIN") || AuthUtils.hasRole("admin");
        if (!uid.equals(ownerId) && !isAdmin) {
            throw new ForbiddenException("You do not own this book");
        }
    }
    private static String trim(String s) { return s==null? null : s.trim(); }
    private static String emptyToNull(String s) { return s==null || s.isBlank() ? null : s; }
    private static Integer v(Integer[] arr, int idx){ return (arr!=null && arr.length>idx)? arr[idx] : null; }

    private static String guessExt(String filename, String contentType) {
        if (filename != null && filename.contains(".")) {
            String e = filename.substring(filename.lastIndexOf('.')+1).toLowerCase();
            if (e.matches("png|jpg|jpeg|webp|gif")) return e;
        }
        if ("image/png".equals(contentType)) return "png";
        if ("image/webp".equals(contentType)) return "webp";
        return "jpg";
    }

    @Override
    public Page<BookResponse> searchAdmin(String q, Integer[] values, String ownerId, Pageable pageable) {
        // reuse existing search; then filter ownerId if provided
        Page<BookResponse> page = search(q, values, pageable);
        if (ownerId == null || ownerId.isBlank()) return page;
        return (Page<BookResponse>) page.map(b -> b).filter(b -> ownerId.equals(b.ownerId()));
    }

    @Override
    public void adminDelete(Long id) {
        repo.deleteById(id);
    }

    @Override
    public void delete(Long id) {
        Book b = repo.findById(id).orElseThrow(() -> new NotFoundException("Book not found"));
        ensureOwner(b.getOwnerId()); // admin is allowed inside ensureOwner()

        // delete cover file if present
        try {
            if (b.getCoverPath() != null && !b.getCoverPath().isBlank()) {
                Path root = Path.of(mediaRoot).toAbsolutePath().normalize();
                Path file = root.resolve(b.getCoverPath()).normalize();
                if (Files.exists(file)) Files.delete(file);
            }
        } catch (IOException ignored) { /* best effort */ }

        repo.delete(b);
    }

}
