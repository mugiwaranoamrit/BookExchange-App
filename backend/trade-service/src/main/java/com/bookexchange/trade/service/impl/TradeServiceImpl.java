package com.bookexchange.trade.service.impl;

import com.bookexchange.trade.dto.*;
import com.bookexchange.trade.exception.*;
import com.bookexchange.trade.mapper.TradeMapper;
import com.bookexchange.trade.model.*;
import com.bookexchange.trade.repo.*;
import com.bookexchange.trade.service.TradeService;
import com.bookexchange.trade.util.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradeServiceImpl implements TradeService {

    private final TradeRepository trades;
    private final TradeItemRepository items;
    private final TradeStatusHistoryRepository history;
    private final TradeMapper mapper;
    private final WebClient.Builder http;

    @Value("${book.service.url:http://book-service}")
    private String bookService;

    @Value("${internal.secret:dev-secret}")
    private String internalSecret;

    @Value("${user.service.url:http://user-service}")
    private String userService;

    // for internal transfer call
    record TransferEntry(Long bookId, String toUserId) {}
    record BulkTransferRequest(List<TransferEntry> transfers) {}

    record BookMini(Long id, String ownerId, Integer value) {}

    // ---------- helper calls ----------

    private BookMini fetchBook(Long id) {
        try {
            Map<?, ?> resp = http
                    .baseUrl(bookService)
                    .build()
                    .get()
                    .uri("/books/{id}", id)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError,
                            r -> r.bodyToMono(String.class)
                                    .map(msg -> new NotFoundException("Book " + id + " not found: " + msg)))
                    .onStatus(HttpStatusCode::is5xxServerError,
                            r -> r.bodyToMono(String.class)
                                    .map(msg -> new RuntimeException("Book service error for " + id + ": " + msg)))
                    .bodyToMono(Map.class)
                    .block();

            if (resp == null) {
                throw new NotFoundException("Book not found: " + id);
            }

            String ownerId = Objects.toString(resp.get("ownerId"), null);
            Integer value = (resp.get("value") == null) ? null
                    : Integer.valueOf(resp.get("value").toString());

            if (ownerId == null || ownerId.isBlank()) {
                throw new IllegalStateException("Book " + id + " response missing ownerId");
            }

            return new BookMini(id, ownerId, value);
        } catch (RuntimeException ex) {
            log.warn("fetchBook({}) failed: {}", id, ex.getMessage());
            throw ex;
        }
    }

    private void assertActiveUser(String uid) {
        if (uid == null) throw new ForbiddenException("Unauthenticated");
    }

    private void addHistory(Long tradeId, TradeStatus st, String by, String note) {
        history.save(TradeStatusHistory.builder()
                .tradeId(tradeId).status(st).byUser(by).note(note).build());
    }

    private int sumValue(List<BookMini> bs) {
        return bs.stream().mapToInt(b -> b.value() == null ? 0 : b.value()).sum();
    }



    @SuppressWarnings("unchecked")
    private Map<String, String> tryInternalBatch(Set<String> ids) {
        if (ids == null || ids.isEmpty()) return Map.of();
        try {
            List<Map<String, Object>> list = http
                    .baseUrl(userService)
                    .build()
                    .get()
                    .uri(uri -> uri.path("/internal/users/basic")
                            .queryParam("ids", ids.toArray())
                            .build())
                    .header("X-Internal-Secret", internalSecret)
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();

            Map<String, String> out = new HashMap<>();
            if (list != null) {
                for (Map<String, Object> m : list) {
                    Object id = m.get("id");
                    Object un = m.get("username");
                    if (id != null && un != null) out.put(id.toString(), un.toString());
                }
            }
            return out;
        } catch (Exception e) {
            // fall through to public single lookups
            log.debug("Internal user batch lookup failed: {}", e.toString());
            return Map.of();
        }
    }


    @SuppressWarnings("unchecked")
    private String trySinglePublic(String id) {
        if (id == null || id.isBlank()) return null;
        try {
            String tok = AuthUtils.currentToken();
            Map<?, ?> resp = http.build()
                    .get()
                    .uri(userService + "/users/{id}", id)
                    .headers(h -> { if (tok != null && !tok.isBlank()) h.setBearerAuth(tok); })
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            if (resp == null) return null;

            String uname = Objects.toString(resp.get("username"), null);
            if (uname == null) uname = Objects.toString(resp.get("fullName"), null);
            if (uname == null) {
                String email = Objects.toString(resp.get("email"), null);
                if (email != null && email.contains("@")) uname = email.substring(0, email.indexOf('@'));
            }
            return uname;
        } catch (Exception e) {
            log.debug("Public user lookup failed for {}: {}", id, e.toString());
            return null;
        }
    }

    /** Wrapper: batch first; for any missing, try single. */
    private Map<String, String> fetchUsernames(Set<String> ids) {
        if (ids == null || ids.isEmpty()) return Map.of();
        Map<String, String> names = new HashMap<>(tryInternalBatch(ids));
        for (String id : ids) {
            if (!names.containsKey(id)) {
                String n = trySinglePublic(id);
                if (n != null) names.put(id, n);
            }
        }
        return names;
    }

    private TradeResponse withNames(Trade t, List<TradeItem> tradeItems) {
        TradeResponse r = mapper.toResponse(t, tradeItems);
        Map<String, String> names = fetchUsernames(Set.of(t.getProposerId(), t.getResponderId()));
        r.setProposerUsername(names.get(t.getProposerId()));
        r.setResponderUsername(names.get(t.getResponderId()));
        return r;
    }

    // ---------- service API ----------

    @Override @Transactional
    public TradeResponse propose(CreateTradeRequest req) {
        String me = AuthUtils.currentUserId();
        assertActiveUser(me);

        List<BookMini> offered = req.offeredBookIds().stream().distinct().map(this::fetchBook).toList();
        List<BookMini> requested = req.requestedBookIds().stream().distinct().map(this::fetchBook).toList();

        if (offered.isEmpty() || requested.isEmpty())
            throw new BadRequestException("Both offered and requested books are required.");

        // Responder must be the single owner of all requested books.
        String responder = requested.get(0).ownerId();
        if (!requested.stream().allMatch(b -> Objects.equals(b.ownerId(), responder)))
            throw new BadRequestException("All requested books must belong to the same user.");

        // Offered books must all belong to the proposer
        if (!offered.stream().allMatch(b -> Objects.equals(b.ownerId(), me)))
            throw new ForbiddenException("You can only offer books you own.");

        // Value rule: offered >= requested
        if (sumValue(offered) < sumValue(requested))
            throw new BadRequestException("Offered value must be at least the requested value.");

        Trade t = trades.save(Trade.builder()
                .proposerId(me).responderId(responder)
                .status(TradeStatus.PROPOSED).note(req.note()).build());

        List<TradeItem> all = new ArrayList<>();
        for (BookMini b : offered)
            all.add(TradeItem.builder().tradeId(t.getId()).bookId(b.id()).ownerId(me).side("OFFERED").build());
        for (BookMini b : requested)
            all.add(TradeItem.builder().tradeId(t.getId()).bookId(b.id()).ownerId(responder).side("REQUESTED").build());
        items.saveAll(all);

        log.info("propose: me={}, offeredOwners={}, requestedOwners={}",
                me,
                offered.stream().map(BookMini::ownerId).distinct().toList(),
                requested.stream().map(BookMini::ownerId).distinct().toList());

        addHistory(t.getId(), TradeStatus.PROPOSED, me, req.note());
        return withNames(t, all);
    }

    private Trade mustGet(Long id) {
        return trades.findById(id).orElseThrow(() -> new NotFoundException("Trade not found"));
    }

    private void checkParty(Trade t, String me) {
        if (!Objects.equals(t.getProposerId(), me) && !Objects.equals(t.getResponderId(), me))
            throw new ForbiddenException("Not a participant of this trade.");
    }

    @Override @Transactional
    public TradeResponse counter(Long id, CounterTradeRequest req) {
        String me = AuthUtils.currentUserId();
        assertActiveUser(me);
        Trade t = mustGet(id);
        checkParty(t, me);
        if (t.getStatus() == TradeStatus.ACCEPTED || t.getStatus() == TradeStatus.COMPLETED)
            throw new BadRequestException("Cannot counter an accepted/completed trade.");

        // Build new sides: the counterparty proposes a new combination
        List<BookMini> offered = req.offeredBookIds().stream().distinct().map(this::fetchBook).toList();
        List<BookMini> requested = req.requestedBookIds().stream().distinct().map(this::fetchBook).toList();

        // Keep proposer/responder roles but allows either party to counter.
        String other = Objects.equals(me, t.getProposerId()) ? t.getResponderId() : t.getProposerId();

        if (!offered.stream().allMatch(b -> Objects.equals(b.ownerId(), me)))
            throw new ForbiddenException("You can only offer books you own.");
        if (!requested.stream().allMatch(b -> Objects.equals(b.ownerId(), other)))
            throw new BadRequestException("Requested books must belong to the other party.");
        if (sumValue(offered) < sumValue(requested))
            throw new BadRequestException("Offered value must be at least the requested value.");

        items.deleteByTradeId(t.getId());
        List<TradeItem> all = new ArrayList<>();
        for (BookMini b : offered)
            all.add(TradeItem.builder().tradeId(t.getId()).bookId(b.id()).ownerId(me).side("OFFERED").build());
        for (BookMini b : requested)
            all.add(TradeItem.builder().tradeId(t.getId()).bookId(b.id()).ownerId(other).side("REQUESTED").build());
        items.saveAll(all);

        t.setStatus(TradeStatus.COUNTERED);
        t.setNote(req.note());
        trades.save(t);
        addHistory(t.getId(), TradeStatus.COUNTERED, me, req.note());
        return withNames(t, all);
    }

    @Override @Transactional
    public TradeResponse accept(Long id) {
        String me = AuthUtils.currentUserId();
        assertActiveUser(me);
        Trade t = mustGet(id);
        checkParty(t, me);

        // who may accept:
        // - PROPOSED  -> responder
        // - COUNTERED -> original proposer
        if (t.getStatus() == TradeStatus.PROPOSED && !Objects.equals(me, t.getResponderId())) {
            throw new ForbiddenException("Only the responder can accept this proposal.");
        }
        if (t.getStatus() == TradeStatus.COUNTERED && !Objects.equals(me, t.getProposerId())) {
            throw new ForbiddenException("Only the proposer can accept a counter.");
        }
        if (t.getStatus() == TradeStatus.ACCEPTED || t.getStatus() == TradeStatus.COMPLETED) {
            throw new BadRequestException("Trade already accepted/completed.");
        }

        t.setStatus(TradeStatus.ACCEPTED);
        trades.save(t);
        addHistory(t.getId(), TradeStatus.ACCEPTED, me, "accepted");
        return withNames(t, items.findByTradeId(id));
    }

    @Override @Transactional
    public TradeResponse cancel(Long id) {
        String me = AuthUtils.currentUserId();
        assertActiveUser(me);
        Trade t = mustGet(id);
        checkParty(t, me);
        if (t.getStatus() == TradeStatus.COMPLETED)
            throw new BadRequestException("Trade already completed.");
        t.setStatus(TradeStatus.CANCELLED);
        trades.save(t);
        addHistory(t.getId(), TradeStatus.CANCELLED, me, "cancelled");
        return withNames(t, items.findByTradeId(id));
    }

    @Override
    @Transactional
    public TradeResponse complete(Long id) {
        String me = AuthUtils.currentUserId();
        assertActiveUser(me);

        Trade t = mustGet(id);
        checkParty(t, me);

        if (t.getStatus() != TradeStatus.ACCEPTED) {
            throw new BadRequestException("Only accepted trades can be completed.");
        }

        // Build transfer list: OFFERED -> responder, REQUESTED -> proposer
        List<TradeItem> allItems = items.findByTradeId(id);
        List<TransferEntry> transfers = new ArrayList<>();

        for (TradeItem it : allItems) {
            if ("OFFERED".equalsIgnoreCase(it.getSide())) {
                transfers.add(new TransferEntry(it.getBookId(), t.getResponderId()));
            } else if ("REQUESTED".equalsIgnoreCase(it.getSide())) {
                transfers.add(new TransferEntry(it.getBookId(), t.getProposerId()));
            }
        }
        if (transfers.isEmpty()) {
            throw new BadRequestException("No items to transfer for this trade.");
        }

        // Call book-service internal endpoint first
        try {
            http.build()
                    .post()
                    .uri(bookService + "/internal/books/transfer")
                    .header("X-Internal-Secret", internalSecret)
                    .bodyValue(new BulkTransferRequest(transfers))
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (Exception ex) {
            throw new RuntimeException("Book ownership transfer failed: " + ex.getMessage(), ex);
        }

        // Now finalize trade
        t.setStatus(TradeStatus.COMPLETED);
        trades.save(t);
        addHistory(t.getId(), TradeStatus.COMPLETED, me, "completed");

        return withNames(t, items.findByTradeId(id));
    }

    @Override
    public TradeResponse get(Long id) {
        Trade t = mustGet(id);
        return withNames(t, items.findByTradeId(id));
    }

    @Override
    public Page<TradeResponse> myTrades(String[] statuses, Pageable pageable) {
        String me = AuthUtils.currentUserId();
        assertActiveUser(me);

        // default tabs in UI
        EnumSet<TradeStatus> defaultSet = EnumSet.of(
                TradeStatus.PROPOSED, TradeStatus.COUNTERED, TradeStatus.ACCEPTED
        );

        EnumSet<TradeStatus> filter = parseStatuses(statuses);
        if (filter.isEmpty()) {
            filter = defaultSet;
        }

        Page<Trade> page = trades.findByUserAndStatusIn(me, me, filter, pageable);

        // batch usernames for this page
        Set<String> ids = new HashSet<>();
        page.forEach(t -> { ids.add(t.getProposerId()); ids.add(t.getResponderId()); });
        Map<String, String> names = fetchUsernames(ids);

        return page.map(t -> {
            TradeResponse r = mapper.toResponse(t, items.findByTradeId(t.getId()));
            r.setProposerUsername(names.get(t.getProposerId()));
            r.setResponderUsername(names.get(t.getResponderId()));
            return r;
        });
    }

    private EnumSet<TradeStatus> parseStatuses(String[] raw) {
        EnumSet<TradeStatus> set = EnumSet.noneOf(TradeStatus.class);
        if (raw == null) return set;
        for (String s : raw) {
            if (s == null || s.isBlank()) continue;
            try {
                set.add(TradeStatus.valueOf(s.trim().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Unknown trade status: " + s);
            }
        }
        return set;
    }
}
