package com.crypto.etl.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "crypto_historical_data", uniqueConstraints = @UniqueConstraint(columnNames = { "cryptocurrency_id",
        "date" }), indexes = {
                @Index(name = "idx_crypto_date", columnList = "cryptocurrency_id, date"),
                @Index(name = "idx_date", columnList = "date")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CryptoHistoricalData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cryptocurrency_id", nullable = false)
    private Cryptocurrency cryptocurrency;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal open;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal high;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal low;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal close;

    @Column(nullable = false, precision = 25, scale = 2)
    private BigDecimal volume;

    @Column(name = "market_cap", precision = 25, scale = 2)
    private BigDecimal marketCap;
}
