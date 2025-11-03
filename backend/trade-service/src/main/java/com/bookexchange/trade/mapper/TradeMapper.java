package com.bookexchange.trade.mapper;

import com.bookexchange.trade.dto.TradeResponse;
import com.bookexchange.trade.model.Trade;
import com.bookexchange.trade.model.TradeItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface TradeMapper {


    default TradeResponse toResponse(Trade t, List<TradeItem> items,String proposerUsername,
                                     String responderUsername) {
        List<Long> offered = items.stream()
                .filter(i -> "OFFERED".equals(i.getSide()))
                .map(TradeItem::getBookId).collect(Collectors.toList());
        List<Long> requested = items.stream()
                .filter(i -> "REQUESTED".equals(i.getSide()))
                .map(TradeItem::getBookId).collect(Collectors.toList());

        return new TradeResponse(
                t.getId(), t.getProposerId(), t.getResponderId(), t.getStatus(), t.getNote(),
                offered, requested, t.getCreatedAt(), t.getUpdatedAt(), proposerUsername, responderUsername
        );
    }

    @Mapping(target = "proposerUsername", ignore = true)
    @Mapping(target = "responderUsername", ignore = true)
    default TradeResponse toResponse(Trade t, List<TradeItem> items) {
        List<Long> offered = items.stream()
                .filter(i -> "OFFERED".equals(i.getSide()))
                .map(TradeItem::getBookId).collect(Collectors.toList());
        List<Long> requested = items.stream()
                .filter(i -> "REQUESTED".equals(i.getSide()))
                .map(TradeItem::getBookId).collect(Collectors.toList());

        return new TradeResponse(
                t.getId(), t.getProposerId(), t.getResponderId(), t.getStatus(), t.getNote(),
                offered, requested, t.getCreatedAt(), t.getUpdatedAt(), null, null
        );
    }
}
