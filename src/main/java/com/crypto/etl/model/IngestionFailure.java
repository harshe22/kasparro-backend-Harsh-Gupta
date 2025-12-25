package com.crypto.etl.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "ingestion_failures", indexes = {
        @Index(name = "idx_failure_timestamp", columnList = "failed_at"),
        @Index(name = "idx_retry_status", columnList = "retry_count, next_retry_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngestionFailure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "ingestion_type", nullable = false, length = 50)
    private IngestionType ingestionType;

    @Column(name = "target_identifier", length = 100)
    private String targetIdentifier;

    @Column(name = "error_message", length = 2000)
    private String errorMessage;

    @Column(name = "stack_trace", columnDefinition = "TEXT")
    private String stackTrace;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries = 3;

    @Column(name = "failed_at", nullable = false)
    private LocalDateTime failedAt;

    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    public enum IngestionType {
        CRYPTOCURRENCY_LIST,
        PRICE_DATA,
        HISTORICAL_DATA
    }

    public enum Status {
        PENDING,
        RETRYING,
        RESOLVED,
        DEAD_LETTER
    }
}
