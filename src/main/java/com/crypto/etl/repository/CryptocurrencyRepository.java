package com.crypto.etl.repository;

import com.crypto.etl.model.Cryptocurrency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CryptocurrencyRepository extends JpaRepository<Cryptocurrency, Long> {

    Optional<Cryptocurrency> findBySymbol(String symbol);

    Optional<Cryptocurrency> findByCoinId(String coinId);

    List<Cryptocurrency> findByIsActiveTrue();

    Page<Cryptocurrency> findByIsActiveTrue(Pageable pageable);

    @Query("SELECT c FROM Cryptocurrency c WHERE c.isActive = true ORDER BY c.marketCapRank ASC")
    List<Cryptocurrency> findTopByMarketCap(Pageable pageable);

    boolean existsBySymbol(String symbol);

    @Query("SELECT COUNT(c) FROM Cryptocurrency c WHERE c.isActive = true")
    long countActiveCryptocurrencies();
}
