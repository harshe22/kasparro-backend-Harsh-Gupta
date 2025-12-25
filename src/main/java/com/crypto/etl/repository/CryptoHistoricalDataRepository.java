package com.crypto.etl.repository;

import com.crypto.etl.model.CryptoHistoricalData;
import com.crypto.etl.model.Cryptocurrency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CryptoHistoricalDataRepository extends JpaRepository<CryptoHistoricalData, Long> {

    Optional<CryptoHistoricalData> findByCryptocurrencyAndDate(
            Cryptocurrency cryptocurrency,
            LocalDate date);

    @Query("SELECT chd FROM CryptoHistoricalData chd WHERE chd.cryptocurrency = :crypto " +
            "AND chd.date BETWEEN :startDate AND :endDate ORDER BY chd.date ASC")
    List<CryptoHistoricalData> findByCryptocurrencyAndDateBetween(
            @Param("crypto") Cryptocurrency cryptocurrency,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    boolean existsByCryptocurrencyAndDate(Cryptocurrency cryptocurrency, LocalDate date);

    @Query("SELECT chd FROM CryptoHistoricalData chd WHERE chd.cryptocurrency = :crypto " +
            "ORDER BY chd.date DESC LIMIT :limit")
    List<CryptoHistoricalData> findLatestByCryptocurrency(
            @Param("crypto") Cryptocurrency cryptocurrency,
            @Param("limit") int limit);
}
