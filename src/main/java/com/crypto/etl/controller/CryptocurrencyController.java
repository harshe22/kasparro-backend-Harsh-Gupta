package com.crypto.etl.controller;

import com.crypto.etl.dto.CryptoPriceDto;
import com.crypto.etl.dto.CryptocurrencyDto;
import com.crypto.etl.exception.ResourceNotFoundException;
import com.crypto.etl.model.CryptoPrice;
import com.crypto.etl.model.Cryptocurrency;
import com.crypto.etl.repository.CryptoPriceRepository;
import com.crypto.etl.repository.CryptocurrencyRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/cryptocurrencies")
@RequiredArgsConstructor
@Tag(name = "Cryptocurrency", description = "Cryptocurrency data and price information APIs")
public class CryptocurrencyController {

    private final CryptocurrencyRepository cryptocurrencyRepository;
    private final CryptoPriceRepository cryptoPriceRepository;

    @GetMapping
    @Operation(summary = "Get all cryptocurrencies", description = "Retrieve a paginated list of all cryptocurrencies")
    public ResponseEntity<Page<CryptocurrencyDto>> getAllCryptocurrencies(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "marketCapRank") String sortBy) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<Cryptocurrency> cryptos = cryptocurrencyRepository.findByIsActiveTrue(pageable);

        Page<CryptocurrencyDto> dtos = cryptos.map(this::convertToDto);

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{symbol}")
    @Operation(summary = "Get cryptocurrency by symbol", description = "Retrieve detailed information about a specific cryptocurrency")
    public ResponseEntity<CryptocurrencyDto> getCryptocurrencyBySymbol(
            @Parameter(description = "Cryptocurrency symbol (e.g., BTC, ETH)") @PathVariable String symbol) {

        Cryptocurrency crypto = cryptocurrencyRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Cryptocurrency", symbol));

        return ResponseEntity.ok(convertToDto(crypto));
    }

    @GetMapping("/{symbol}/price")
    @Operation(summary = "Get latest price", description = "Get the most recent price for a cryptocurrency")
    public ResponseEntity<CryptoPriceDto> getLatestPrice(
            @Parameter(description = "Cryptocurrency symbol") @PathVariable String symbol) {

        Cryptocurrency crypto = cryptocurrencyRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Cryptocurrency", symbol));

        CryptoPrice price = cryptoPriceRepository.findLatestByCryptocurrency(crypto)
                .orElseThrow(() -> new ResourceNotFoundException("Price data not available for " + symbol));

        return ResponseEntity.ok(convertToPriceDto(price));
    }

    @GetMapping("/{symbol}/price/history")
    @Operation(summary = "Get price history", description = "Retrieve historical price data for a cryptocurrency within a date range")
    public ResponseEntity<List<CryptoPriceDto>> getPriceHistory(
            @Parameter(description = "Cryptocurrency symbol") @PathVariable String symbol,
            @Parameter(description = "Start date and time (ISO format)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "End date and time (ISO format)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        Cryptocurrency crypto = cryptocurrencyRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Cryptocurrency", symbol));

        List<CryptoPrice> prices = cryptoPriceRepository.findByCryptocurrencyAndTimestampBetween(
                crypto, startDate, endDate);

        List<CryptoPriceDto> dtos = prices.stream()
                .map(this::convertToPriceDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/top")
    @Operation(summary = "Get top cryptocurrencies", description = "Get top N cryptocurrencies by market cap rank")
    public ResponseEntity<List<CryptocurrencyDto>> getTopCryptocurrencies(
            @Parameter(description = "Number of top cryptocurrencies to retrieve") @RequestParam(defaultValue = "10") int limit) {

        Pageable pageable = PageRequest.of(0, limit);
        List<Cryptocurrency> topCryptos = cryptocurrencyRepository.findTopByMarketCap(pageable);

        List<CryptocurrencyDto> dtos = topCryptos.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    private CryptocurrencyDto convertToDto(Cryptocurrency crypto) {
        return CryptocurrencyDto.builder()
                .id(crypto.getId())
                .symbol(crypto.getSymbol())
                .name(crypto.getName())
                .coinId(crypto.getCoinId())
                .marketCapRank(crypto.getMarketCapRank())
                .description(crypto.getDescription())
                .logoUrl(crypto.getLogoUrl())
                .websiteUrl(crypto.getWebsiteUrl())
                .isActive(crypto.getIsActive())
                .createdAt(crypto.getCreatedAt())
                .updatedAt(crypto.getUpdatedAt())
                .build();
    }

    private CryptoPriceDto convertToPriceDto(CryptoPrice price) {
        return CryptoPriceDto.builder()
                .id(price.getId())
                .symbol(price.getCryptocurrency().getSymbol())
                .name(price.getCryptocurrency().getName())
                .priceUsd(price.getPriceUsd())
                .marketCapUsd(price.getMarketCapUsd())
                .volume24hUsd(price.getVolume24hUsd())
                .circulatingSupply(price.getCirculatingSupply())
                .totalSupply(price.getTotalSupply())
                .maxSupply(price.getMaxSupply())
                .percentChange1h(price.getPercentChange1h())
                .percentChange24h(price.getPercentChange24h())
                .percentChange7d(price.getPercentChange7d())
                .dataSource(price.getDataSource().name())
                .timestamp(price.getTimestamp())
                .build();
    }
}
