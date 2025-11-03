package com.bookexchange.trade.controller;

import com.bookexchange.trade.dto.*;
import com.bookexchange.trade.security.ActiveUserGuard;
import com.bookexchange.trade.service.TradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/trades")
@RequiredArgsConstructor
public class TradeController {

    private final TradeService service;

    @PostMapping
    //@PreAuthorize("@activeUserGuard.isActive()")
    //@PreAuthorize("isAuthenticated()")
    public TradeResponse propose(@RequestBody CreateTradeRequest req) {
        return service.propose(req);
    }

    @PostMapping("/{id}/counter")
    //@PreAuthorize("@activeUserGuard.isActive()")
    //@PreAuthorize("isAuthenticated()")
    public TradeResponse counter(@PathVariable Long id, @RequestBody CounterTradeRequest req) {
        return service.counter(id, req);
    }

    @PostMapping("/{id}/accept")
    //@PreAuthorize("@activeUserGuard.isActive()")
    //@PreAuthorize("isAuthenticated()")
    public TradeResponse accept(@PathVariable Long id) {
        return service.accept(id);
    }

    @PostMapping("/{id}/cancel")
    //@PreAuthorize("@activeUserGuard.isActive()")
    //@PreAuthorize("isAuthenticated()")
    public TradeResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PostMapping("/{id}/complete")
    //@PreAuthorize("@activeUserGuard.isActive()")
    //@PreAuthorize("isAuthenticated()")
    public TradeResponse complete(@PathVariable Long id) {
        return service.complete(id);
    }

    @GetMapping("/{id}")
    //@PreAuthorize("@activeUserGuard.isActive()")
    //@PreAuthorize("isAuthenticated()")
    public TradeResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    //@PreAuthorize("@activeUserGuard.isActive()")
    //@PreAuthorize("isAuthenticated()")
    public Page<TradeResponse> myTrades(
            @RequestParam(value = "status", required = false) String[] statuses,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size) {

        Pageable p = PageRequest.of(Math.max(page, 0), Math.min(size, 100), Sort.by(Sort.Direction.DESC, "id"));
        return service.myTrades(statuses, p);
    }

    /** Map enum parse issues to 400 instead of 500 */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badEnum(IllegalArgumentException ex) {
        return Map.of("error", "Invalid status value", "detail", ex.getMessage());
    }
}
