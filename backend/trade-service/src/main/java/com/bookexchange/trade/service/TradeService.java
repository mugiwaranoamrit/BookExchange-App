package com.bookexchange.trade.service;

import com.bookexchange.trade.dto.*;
import com.bookexchange.trade.model.TradeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TradeService {
    TradeResponse propose(CreateTradeRequest req);
    TradeResponse counter(Long id, CounterTradeRequest req);
    TradeResponse accept(Long id);
    TradeResponse cancel(Long id);
    TradeResponse complete(Long id);
    TradeResponse get(Long id);
    Page<TradeResponse> myTrades(String[] statuses, Pageable pageable);
}
