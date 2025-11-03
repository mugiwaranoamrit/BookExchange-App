package com.bookexchange.trade.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Component("activeUserGuard")
@RequiredArgsConstructor
public class ActiveUserGuard {

    private final WebClient.Builder http;

    @Value("${user.service.url:http://user-service}")
    private String userService;

    public boolean isActive() {
        try {
            Map<?, ?> me = http.build()
                    .get()
                    .uri(userService + "/users/me")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, r -> Mono.error(new IllegalStateException("user-service error")))
                    .bodyToMono(Map.class)
                    .block(Duration.ofSeconds(3));

            if (me == null) return false;

            Object active = me.get("active");
            if (active instanceof Boolean b) return b;

            Object status = me.get("status");
            return status != null && "ACTIVE".equalsIgnoreCase(status.toString());
        } catch (WebClientResponseException.Unauthorized e) {
            // token missing/invalid for downstream
            return false;
        } catch (WebClientResponseException.NotFound e) {
            // profile not created yet
            return false;
        } catch (WebClientResponseException e) {
            // other downstream errors – fail closed but do not throw 500
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
