package com.crypto.etl.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CryptoPriceDto {

    private Long id;
    private String symbol;
    private String name;
    private BigDecimal priceUsd;
    private BigDecimal marketCapUsd;
    private BigDecimal volume24hUsd;
    private BigDecimal circulatingSupply;
    private BigDecimal totalSupply;
    private BigDecimal maxSupply;
    private BigDecimal percentChange1h;
    private BigDecimal percentChange24h;
    private BigDecimal percentChange7d;
    private String dataSource;
    private LocalDateTime timestamp;
}
