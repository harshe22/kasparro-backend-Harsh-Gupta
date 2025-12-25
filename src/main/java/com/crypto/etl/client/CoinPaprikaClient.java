package com.crypto.etl.client;

import com.crypto.etl.client.dto.coinpaprika.CoinPaprikaCoinResponse;
import com.crypto.etl.client.dto.coinpaprika.CoinPaprikaTickerResponse;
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

import java.util.List;

@Slf4j
@Component
public class CoinPaprikaClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String apiKey;

    public CoinPaprikaClient(
            RestTemplate restTemplate,
            @Value("${api.coinpaprika.base-url}") String baseUrl,
            @Value("${api.coinpaprika.api-key}") String apiKey) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    @CircuitBreaker(name = "coinpaprika", fallbackMethod = "getCoinsFallback")
    @Retry(name = "coinpaprika")
    @RateLimiter(name = "coinpaprika")
    public List<CoinPaprikaCoinResponse> getCoins() {
        log.debug("Fetching coins list from CoinPaprika");
        String url = baseUrl + "/coins";

        ResponseEntity<List<CoinPaprikaCoinResponse>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CoinPaprikaCoinResponse>>() {
                });

        log.info("Successfully fetched {} coins from CoinPaprika",
                response.getBody() != null ? response.getBody().size() : 0);
        return response.getBody();
    }

    @CircuitBreaker(name = "coinpaprika", fallbackMethod = "getTickersFallback")
    @Retry(name = "coinpaprika")
    @RateLimiter(name = "coinpaprika")
    public List<CoinPaprikaTickerResponse> getTickers() {
        log.debug("Fetching tickers from CoinPaprika");
        String url = baseUrl + "/tickers";

        ResponseEntity<List<CoinPaprikaTickerResponse>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CoinPaprikaTickerResponse>>() {
                });

        log.info("Successfully fetched {} tickers from CoinPaprika",
                response.getBody() != null ? response.getBody().size() : 0);
        return response.getBody();
    }

    @CircuitBreaker(name = "coinpaprika", fallbackMethod = "getTickerFallback")
    @Retry(name = "coinpaprika")
    @RateLimiter(name = "coinpaprika")
    public CoinPaprikaTickerResponse getTicker(String coinId) {
        log.debug("Fetching ticker for {} from CoinPaprika", coinId);
        String url = baseUrl + "/tickers/" + coinId;

        CoinPaprikaTickerResponse response = restTemplate.getForObject(url, CoinPaprikaTickerResponse.class);

        log.info("Successfully fetched ticker for {} from CoinPaprika", coinId);
        return response;
    }

    // Fallback methods
    private List<CoinPaprikaCoinResponse> getCoinsFallback(Exception e) {
        log.error("CoinPaprika coins API failed, circuit breaker activated", e);
        return List.of();
    }

    private List<CoinPaprikaTickerResponse> getTickersFallback(Exception e) {
        log.error("CoinPaprika tickers API failed, circuit breaker activated", e);
        return List.of();
    }

    private CoinPaprikaTickerResponse getTickerFallback(String coinId, Exception e) {
        log.error("CoinPaprika ticker API failed for {}, circuit breaker activated", coinId, e);
        return null;
    }
}
