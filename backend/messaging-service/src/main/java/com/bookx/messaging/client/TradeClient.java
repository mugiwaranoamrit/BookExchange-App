package com.bookx.messaging.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
public class TradeClient {
    private final WebClient webClient;

    public TradeClient(@Value("${clients.trade.base-url}") String base) {
        this.webClient = WebClient.builder().baseUrl(base).build();
    }

    @SuppressWarnings("unchecked")
    public List<String> getParticipants(String exchangeId) {
        try {
            String token = ((Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getTokenValue();
            Map<String,Object> resp = webClient.get()
                    .uri("/internal/trades/{id}/participants", exchangeId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return (List<String>) resp.get("participants"); // expect [requesterUserId, ownerUserId]
        } catch (Exception e) {
            return null; // gracefully fallback to request payload
        }
    }
}
