package com.crypto.etl.service;

import com.crypto.etl.model.IngestionFailure;
import com.crypto.etl.repository.IngestionFailureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IngestionRecoveryService {

    private final IngestionFailureRepository failureRepository;
    private final DataIngestionService dataIngestionService;

    @Value("${etl.recovery.max-retry-attempts:3}")
    private int maxRetryAttempts;

    @Value("${etl.recovery.initial-backoff-ms:1000}")
    private long initialBackoffMs;

    @Value("${etl.recovery.backoff-multiplier:2.0}")
    private double backoffMultiplier;

    /**
     * Runs every 5 minutes to retry failed ingestions
     */
    @Scheduled(fixedDelay = 300000) // 5 minutes
    @Transactional
    public void retryFailedIngestions() {
        List<IngestionFailure> pendingRetries = failureRepository.findPendingRetries(LocalDateTime.now());

        if (pendingRetries.isEmpty()) {
            return;
        }

        log.info("Found {} failed ingestions to retry", pendingRetries.size());

        for (IngestionFailure failure : pendingRetries) {
            try {
                retryIngestion(failure);
            } catch (Exception e) {
                log.error("Failed to retry ingestion for {}", failure.getTargetIdentifier(), e);
            }
        }
    }

    private void retryIngestion(IngestionFailure failure) {
        log.info("Retrying ingestion: type={}, target={}, attempt={}/{}",
                failure.getIngestionType(),
                failure.getTargetIdentifier(),
                failure.getRetryCount() + 1,
                failure.getMaxRetries());

        failure.setStatus(IngestionFailure.Status.RETRYING);
        failure.setRetryCount(failure.getRetryCount() + 1);

        boolean success = false;

        try {
            switch (failure.getIngestionType()) {
                case CRYPTOCURRENCY_LIST:
                    dataIngestionService.ingestCryptocurrencyData();
                    success = true;
                    break;

                case PRICE_DATA:
                    dataIngestionService.ingestPriceData();
                    success = true;
                    break;

                case HISTORICAL_DATA:
                    // Future implementation
                    log.warn("Historical data retry not yet implemented");
                    break;
            }

            if (success) {
                failure.setStatus(IngestionFailure.Status.RESOLVED);
                failure.setResolvedAt(LocalDateTime.now());
                log.info("Successfully recovered ingestion for {}", failure.getTargetIdentifier());
            }
        } catch (Exception e) {
            log.error("Retry attempt failed for {}", failure.getTargetIdentifier(), e);

            if (failure.getRetryCount() >= failure.getMaxRetries()) {
                failure.setStatus(IngestionFailure.Status.DEAD_LETTER);
                log.error("Moving ingestion to dead letter queue after {} attempts: {}",
                        failure.getRetryCount(), failure.getTargetIdentifier());
            } else {
                failure.setStatus(IngestionFailure.Status.PENDING);
                long backoffMs = calculateBackoff(failure.getRetryCount());
                failure.setNextRetryAt(LocalDateTime.now().plusSeconds(backoffMs / 1000));
            }
        }

        failureRepository.save(failure);
    }

    private long calculateBackoff(int retryCount) {
        return (long) (initialBackoffMs * Math.pow(backoffMultiplier, retryCount));
    }

    public long getDeadLetterCount() {
        return failureRepository.countByStatus(IngestionFailure.Status.DEAD_LETTER);
    }

    public long getPendingRetryCount() {
        return failureRepository.countByStatus(IngestionFailure.Status.PENDING);
    }
}
