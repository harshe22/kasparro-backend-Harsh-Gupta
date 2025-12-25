package com.crypto.etl.client;

import com.crypto.etl.client.dto.coingecko.CoinGeckoCoinResponse;
import com.crypto.etl.client.dto.coingecko.CoinGeckoMarketResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Slf4j
@Component
public class CoinGeckoClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String apiKey;

    public CoinGeckoClient(
            RestTemplate restTemplate,
            @Value("${api.coingecko.base-url}") String baseUrl,
            @Value("${api.coingecko.api-key}") String apiKey) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    @CircuitBreaker(name = "coingecko", fallbackMethod = "getCoinsFallback")
    @Retry(name = "coingecko")
    @RateLimiter(name = "coingecko")
    public List<CoinGeckoCoinResponse> getCoinsList() {
        log.debug("Fetching coins list from CoinGecko");
        String url = baseUrl + "/coins/list";

        ResponseEntity<List<CoinGeckoCoinResponse>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CoinGeckoCoinResponse>>() {
                });

        log.info("Successfully fetched {} coins from CoinGecko",
                response.getBody() != null ? response.getBody().size() : 0);
        return response.getBody();
    }

    @CircuitBreaker(name = "coingecko", fallbackMethod = "getMarketsFallback")
    @Retry(name = "coingecko")
    @RateLimiter(name = "coingecko")
    public List<CoinGeckoMarketResponse> getCoinsMarkets(String vsCurrency, int perPage, int page) {
        log.debug("Fetching markets from CoinGecko (page: {}, perPage: {})", page, perPage);

        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/coins/markets")
                .queryParam("vs_currency", vsCurrency)
                .queryParam("order", "market_cap_desc")
                .queryParam("per_page", perPage)
                .queryParam("page", page)
                .queryParam("sparkline", false)
                .toUriString();

        ResponseEntity<List<CoinGeckoMarketResponse>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CoinGeckoMarketResponse>>() {
                });

        log.info("Successfully fetched {} market entries from CoinGecko",
                response.getBody() != null ? response.getBody().size() : 0);
        return response.getBody();
    }

    @CircuitBreaker(name = "coingecko", fallbackMethod = "getTopMarketsFallback")
    @Retry(name = "coingecko")
    @RateLimiter(name = "coingecko")
    public List<CoinGeckoMarketResponse> getTopMarkets(int limit) {
        return getCoinsMarkets("usd", limit, 1);
    }

    // Fallback methods
    private List<CoinGeckoCoinResponse> getCoinsFallback(Exception e) {
        log.error("CoinGecko coins list API failed, circuit breaker activated", e);
        return List.of();
    }

    private List<CoinGeckoMarketResponse> getMarketsFallback(String vsCurrency, int perPage, int page, Exception e) {
        log.error("CoinGecko markets API failed, circuit breaker activated", e);
        return List.of();
    }

    private List<CoinGeckoMarketResponse> getTopMarketsFallback(int limit, Exception e) {
        log.error("CoinGecko top markets API failed, circuit breaker activated", e);
        return List.of();
    }
}
