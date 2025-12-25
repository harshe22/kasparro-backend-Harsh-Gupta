package com.crypto.etl.service;

import com.crypto.etl.client.CoinGeckoClient;
import com.crypto.etl.client.CoinPaprikaClient;
import com.crypto.etl.client.dto.coingecko.CoinGeckoMarketResponse;
import com.crypto.etl.client.dto.coinpaprika.CoinPaprikaTickerResponse;
import com.crypto.etl.model.CryptoPrice;
import com.crypto.etl.model.Cryptocurrency;
import com.crypto.etl.model.IngestionFailure;
import com.crypto.etl.repository.CryptoPriceRepository;
import com.crypto.etl.repository.CryptocurrencyRepository;
import com.crypto.etl.repository.IngestionFailureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataIngestionService {

    private final CoinPaprikaClient coinPaprikaClient;
    private final CoinGeckoClient coinGeckoClient;
    private final CryptocurrencyRepository cryptocurrencyRepository;
    private final CryptoPriceRepository cryptoPriceRepository;
    private final IngestionFailureRepository ingestionFailureRepository;
    private final DataTransformationService transformationService;

    @Value("${etl.ingestion.top-coins-limit:100}")
    private int topCoinsLimit;

    @Value("${etl.ingestion.batch-size:50}")
    private int batchSize;

    @Transactional
    public void ingestCryptocurrencyData() {
        log.info("Starting cryptocurrency data ingestion");

        try {
            // Fetch from CoinGecko (primary source for metadata)
            List<CoinGeckoMarketResponse> geckoMarkets = coinGeckoClient.getTopMarkets(topCoinsLimit);

            int savedCount = 0;
            for (CoinGeckoMarketResponse market : geckoMarkets) {
                try {
                    Cryptocurrency crypto = transformationService.transformCoinGeckoToCryptocurrency(market);

                    Optional<Cryptocurrency> existing = cryptocurrencyRepository.findBySymbol(
                            crypto.getSymbol().toUpperCase());

                    if (existing.isPresent()) {
                        // Update existing
                        Cryptocurrency existingCrypto = existing.get();
                        existingCrypto.setName(crypto.getName());
                        existingCrypto.setMarketCapRank(crypto.getMarketCapRank());
                        existingCrypto.setLogoUrl(crypto.getLogoUrl());
                        existingCrypto.setCoinId(crypto.getCoinId());
                        cryptocurrencyRepository.save(existingCrypto);
                    } else {
                        // Save new
                        cryptocurrencyRepository.save(crypto);
                    }
                    savedCount++;
                } catch (Exception e) {
                    log.error("Failed to process cryptocurrency: {}", market.getSymbol(), e);
                    recordFailure(IngestionFailure.IngestionType.CRYPTOCURRENCY_LIST,
                            market.getSymbol(), e);
                }
            }

            log.info("Successfully ingested {} cryptocurrencies", savedCount);
        } catch (Exception e) {
            log.error("Failed to ingest cryptocurrency data", e);
            recordFailure(IngestionFailure.IngestionType.CRYPTOCURRENCY_LIST, "bulk", e);
            throw new RuntimeException("Cryptocurrency ingestion failed", e);
        }
    }

    @Transactional
    public void ingestPriceData() {
        log.info("Starting price data ingestion");

        try {
            // Get active cryptocurrencies
            List<Cryptocurrency> activeCryptos = cryptocurrencyRepository.findByIsActiveTrue();
            log.info("Found {} active cryptocurrencies to update prices for", activeCryptos.size());

            // Fetch from CoinGecko
            ingestPricesFromCoinGecko();

            // Fetch from CoinPaprika
            ingestPricesFromCoinPaprika();

            log.info("Price data ingestion completed successfully");
        } catch (Exception e) {
            log.error("Failed to ingest price data", e);
            recordFailure(IngestionFailure.IngestionType.PRICE_DATA, "bulk", e);
            throw new RuntimeException("Price ingestion failed", e);
        }
    }

    private void ingestPricesFromCoinGecko() {
        try {
            List<CoinGeckoMarketResponse> markets = coinGeckoClient.getTopMarkets(topCoinsLimit);
            LocalDateTime timestamp = LocalDateTime.now();

            int savedCount = 0;
            for (CoinGeckoMarketResponse market : markets) {
                try {
                    Optional<Cryptocurrency> cryptoOpt = cryptocurrencyRepository.findBySymbol(
                            market.getSymbol().toUpperCase());

                    if (cryptoOpt.isPresent()) {
                        Cryptocurrency crypto = cryptoOpt.get();

                        // Check if price already exists for this timestamp
                        if (!cryptoPriceRepository.existsByCryptocurrencyAndTimestampAndDataSource(
                                crypto, timestamp, CryptoPrice.DataSource.COINGECKO)) {

                            CryptoPrice price = transformationService.transformCoinGeckoToPrice(
                                    market, crypto, timestamp);
                            cryptoPriceRepository.save(price);
                            savedCount++;
                        }
                    }
                } catch (Exception e) {
                    log.error("Failed to save CoinGecko price for {}", market.getSymbol(), e);
                    recordFailure(IngestionFailure.IngestionType.PRICE_DATA, market.getSymbol(), e);
                }
            }

            log.info("Saved {} prices from CoinGecko", savedCount);
        } catch (Exception e) {
            log.error("Failed to fetch prices from CoinGecko", e);
            throw e;
        }
    }

    private void ingestPricesFromCoinPaprika() {
        try {
            List<CoinPaprikaTickerResponse> tickers = coinPaprikaClient.getTickers();
            LocalDateTime timestamp = LocalDateTime.now();

            int savedCount = 0;
            for (CoinPaprikaTickerResponse ticker : tickers) {
                try {
                    Optional<Cryptocurrency> cryptoOpt = cryptocurrencyRepository.findBySymbol(
                            ticker.getSymbol().toUpperCase());

                    if (cryptoOpt.isPresent()) {
                        Cryptocurrency crypto = cryptoOpt.get();

                        // Check if price already exists for this timestamp
                        if (!cryptoPriceRepository.existsByCryptocurrencyAndTimestampAndDataSource(
                                crypto, timestamp, CryptoPrice.DataSource.COINPAPRIKA)) {

                            CryptoPrice price = transformationService.transformCoinPaprikaToPrice(
                                    ticker, crypto, timestamp);
                            cryptoPriceRepository.save(price);
                            savedCount++;
                        }
                    }
                } catch (Exception e) {
                    log.error("Failed to save CoinPaprika price for {}", ticker.getSymbol(), e);
                    recordFailure(IngestionFailure.IngestionType.PRICE_DATA, ticker.getSymbol(), e);
                }
            }

            log.info("Saved {} prices from CoinPaprika", savedCount);
        } catch (Exception e) {
            log.error("Failed to fetch prices from CoinPaprika", e);
            // Don't throw - CoinGecko data might have succeeded
        }
    }

    private void recordFailure(IngestionFailure.IngestionType type, String identifier, Exception e) {
        try {
            IngestionFailure failure = IngestionFailure.builder()
                    .ingestionType(type)
                    .targetIdentifier(identifier)
                    .errorMessage(e.getMessage())
                    .stackTrace(getStackTraceAsString(e))
                    .retryCount(0)
                    .maxRetries(3)
                    .failedAt(LocalDateTime.now())
                    .nextRetryAt(LocalDateTime.now().plusMinutes(5))
                    .status(IngestionFailure.Status.PENDING)
                    .build();

            ingestionFailureRepository.save(failure);
        } catch (Exception ex) {
            log.error("Failed to record ingestion failure", ex);
        }
    }

    private String getStackTraceAsString(Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.toString()).append("\n");
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
            if (sb.length() > 1900)
                break; // Limit size
        }
        return sb.toString();
    }
}
