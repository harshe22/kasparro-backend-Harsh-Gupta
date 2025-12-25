package com.crypto.etl.repository;

import com.crypto.etl.model.IngestionFailure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IngestionFailureRepository extends JpaRepository<IngestionFailure, Long> {

    @Query("SELECT if FROM IngestionFailure if WHERE if.status = 'PENDING' " +
            "AND if.nextRetryAt <= :now AND if.retryCount < if.maxRetries " +
            "ORDER BY if.nextRetryAt ASC")
    List<IngestionFailure> findPendingRetries(@Param("now") LocalDateTime now);

    List<IngestionFailure> findByStatusAndRetryCountGreaterThanEqual(
            IngestionFailure.Status status,
            Integer retryCount);

    @Query("SELECT if FROM IngestionFailure if WHERE if.status = 'DEAD_LETTER' " +
            "ORDER BY if.failedAt DESC")
    List<IngestionFailure> findDeadLetterFailures();

    long countByStatus(IngestionFailure.Status status);
}
