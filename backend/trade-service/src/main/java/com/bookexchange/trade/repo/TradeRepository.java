package com.bookexchange.trade.repo;

import com.bookexchange.trade.model.Trade;
import com.bookexchange.trade.model.TradeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    @Query("""
           select t from Trade t
           where (t.proposerId = :proposerId or t.responderId = :responderId)
             and t.status in :statuses
           """)
    Page<Trade> findByProposerIdOrResponderIdAndStatusIn(
            @Param("proposerId") String proposerId,
            @Param("responderId") String responderId,
            @Param("statuses") Collection<TradeStatus> statuses,
            Pageable p
    );

    @Query("""
           select t from Trade t
           where (t.proposerId = :proposerId or t.responderId = :responderId)
           """)
    Page<Trade> findByProposerIdOrResponderId(
            @Param("proposerId") String proposerId,
            @Param("responderId") String responderId,
            Pageable p
    );

    default Page<Trade> findByUserAndStatusIn(String proposerId, String responderId,
                                              Collection<TradeStatus> statuses, Pageable p) {
        return findByProposerIdOrResponderIdAndStatusIn(proposerId, responderId, statuses, p);
    }
}
