package com.bookexchange.trade.repo;

import com.bookexchange.trade.model.TradeStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeStatusHistoryRepository extends JpaRepository<TradeStatusHistory, Long> {}
