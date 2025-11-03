package com.bookexchange.book.web;

import com.bookexchange.book.model.Book;
import com.bookexchange.book.repo.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/internal/books")
@RequiredArgsConstructor
public class InternalBookController {

    private final BookRepository repo;

    @Value("${app.internal.secret:dev-secret}")
    private String internalSecret;

    // payload types
    public record TransferEntry(Long bookId, String toUserId) {}
    public record BulkTransferRequest(List<TransferEntry> transfers) {}

    @PostMapping("/transfer")
    public ResponseEntity<?> bulkTransfer(
            @RequestBody BulkTransferRequest req,
            @RequestHeader(name = "X-Internal-Secret", required = false) String providedSecret) {

        if (!Objects.equals(providedSecret, internalSecret)) {
            return ResponseEntity.status(403).body(Map.of("message", "forbidden"));
        }
        if (req == null || req.transfers() == null || req.transfers().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "no transfers"));
        }

        List<Long> notFound = new ArrayList<>();
        int updated = 0;

        for (TransferEntry t : req.transfers()) {
            if (t == null || t.bookId() == null || t.toUserId() == null || t.toUserId().isBlank()) continue;
            Optional<Book> ob = repo.findById(t.bookId());
            if (ob.isEmpty()) { notFound.add(t.bookId()); continue; }
            Book b = ob.get();
            b.setOwnerId(t.toUserId());
            repo.save(b);
            updated++;
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("updated", updated);
        if (!notFound.isEmpty()) res.put("notFound", notFound);
        return ResponseEntity.ok(res);
    }
}
