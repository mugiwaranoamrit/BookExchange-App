package com.bookexchange.trade.repo;

import com.bookexchange.trade.model.TradeItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeItemRepository extends JpaRepository<TradeItem, Long> {
    List<TradeItem> findByTradeId(Long tradeId);
    void deleteByTradeId(Long tradeId);
}
