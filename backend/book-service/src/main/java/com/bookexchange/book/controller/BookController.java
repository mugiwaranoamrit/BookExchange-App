package com.bookexchange.book.controller;

import com.bookexchange.book.dto.*;
import com.bookexchange.book.service.BookService;
import com.bookexchange.book.service.OcrService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService service;
    private final OcrService ocrService;

    //@PreAuthorize("@activeUserGuard.isActive()")
    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest req) {
        BookResponse saved = service.create(req);

        java.net.URI location = org.springframework.web.servlet.support.ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.id())
                .toUri();

        return ResponseEntity.created(location).body(saved);
    }


    @GetMapping("/{id}")
    public BookResponse get(@PathVariable Long id) {
        return service.get(id);
    }


    @GetMapping
    public Page<BookResponse> browse(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "value", required = false) Integer[] values,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size) {

        Pageable p = PageRequest.of(Math.max(page, 0), Math.min(size, 100),
                Sort.by(Sort.Direction.DESC, "id"));
        String term = (q == null) ? "" : q.trim();
        return service.search(term, values, p);
    }


    @GetMapping("/search")
    public Page<BookResponse> search(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "value", required = false) Integer[] values,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size) {
        return browse(q, values, page, size);
    }

    @GetMapping("/mine")
    public Page<BookResponse> mine(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size) {
        Pageable p = PageRequest.of(Math.max(page, 0), Math.min(size, 100),
                Sort.by(Sort.Direction.DESC, "id"));
        return service.mine(p);
    }

    //@PreAuthorize("@activeUserGuard.isActive()")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody UpdateBookRequest req) {
        return service.update(id, req);
    }

    //@PreAuthorize("@activeUserGuard.isActive()")
    @PutMapping(path = "/{id}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BookResponse uploadCover(@PathVariable("id") Long id,
                                    @RequestParam("file") MultipartFile file) {
        return service.setCover(id, file);
    }


    @PostMapping(path = "/ocr", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER')")
    public BookDraft ocr(@RequestParam("file") MultipartFile file) {
        return ocrService.extract(file);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); // owner or admin enforced inside service
        return ResponseEntity.noContent().build();
    }
}
