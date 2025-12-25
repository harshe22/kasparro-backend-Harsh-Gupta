package com.crypto.etl.repository;

import com.crypto.etl.model.CryptoPrice;
import com.crypto.etl.model.Cryptocurrency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CryptoPriceRepository extends JpaRepository<CryptoPrice, Long> {

    @Query("SELECT cp FROM CryptoPrice cp WHERE cp.cryptocurrency = :crypto " +
            "ORDER BY cp.timestamp DESC LIMIT 1")
    Optional<CryptoPrice> findLatestByCryptocurrency(@Param("crypto") Cryptocurrency cryptocurrency);

    @Query("SELECT cp FROM CryptoPrice cp WHERE cp.cryptocurrency = :crypto " +
            "AND cp.timestamp BETWEEN :startTime AND :endTime " +
            "ORDER BY cp.timestamp ASC")
    List<CryptoPrice> findByCryptocurrencyAndTimestampBetween(
            @Param("crypto") Cryptocurrency cryptocurrency,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    Page<CryptoPrice> findByCryptocurrency(Cryptocurrency cryptocurrency, Pageable pageable);

    @Query("SELECT cp FROM CryptoPrice cp WHERE cp.timestamp >= :since ORDER BY cp.timestamp DESC")
    List<CryptoPrice> findRecentPrices(@Param("since") LocalDateTime since);

    boolean existsByCryptocurrencyAndTimestampAndDataSource(
            Cryptocurrency cryptocurrency,
            LocalDateTime timestamp,
            CryptoPrice.DataSource dataSource);

    @Query("SELECT cp FROM CryptoPrice cp WHERE cp.cryptocurrency.id IN :cryptoIds " +
            "AND cp.timestamp = (SELECT MAX(cp2.timestamp) FROM CryptoPrice cp2 " +
            "WHERE cp2.cryptocurrency.id = cp.cryptocurrency.id)")
    List<CryptoPrice> findLatestPricesForCryptocurrencies(@Param("cryptoIds") List<Long> cryptoIds);
}
