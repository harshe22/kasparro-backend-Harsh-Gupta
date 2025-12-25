package com.crypto.etl.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "crypto_prices", uniqueConstraints = @UniqueConstraint(columnNames = { "cryptocurrency_id", "timestamp",
        "data_source" }), indexes = {
                @Index(name = "idx_crypto_timestamp", columnList = "cryptocurrency_id, timestamp"),
                @Index(name = "idx_timestamp", columnList = "timestamp")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CryptoPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cryptocurrency_id", nullable = false)
    private Cryptocurrency cryptocurrency;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal priceUsd;

    @Column(name = "market_cap_usd", precision = 25, scale = 2)
    private BigDecimal marketCapUsd;

    @Column(name = "volume_24h_usd", precision = 25, scale = 2)
    private BigDecimal volume24hUsd;

    @Column(name = "circulating_supply", precision = 25, scale = 2)
    private BigDecimal circulatingSupply;

    @Column(name = "total_supply", precision = 25, scale = 2)
    private BigDecimal totalSupply;

    @Column(name = "max_supply", precision = 25, scale = 2)
    private BigDecimal maxSupply;

    @Column(name = "percent_change_1h", precision = 10, scale = 4)
    private BigDecimal percentChange1h;

    @Column(name = "percent_change_24h", precision = 10, scale = 4)
    private BigDecimal percentChange24h;

    @Column(name = "percent_change_7d", precision = 10, scale = 4)
    private BigDecimal percentChange7d;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_source", nullable = false, length = 20)
    private DataSource dataSource;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public enum DataSource {
        COINPAPRIKA,
        COINGECKO
    }
}
