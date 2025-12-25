package com.crypto.etl.controller;

import com.crypto.etl.service.IngestionRecoveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Tag(name = "Health", description = "Application health and monitoring endpoints")
public class HealthController implements HealthIndicator {

    private final IngestionRecoveryService recoveryService;

    @Override
    public Health health() {
        Map<String, Object> details = new HashMap<>();
        details.put("deadLetterCount", recoveryService.getDeadLetterCount());
        details.put("pendingRetryCount", recoveryService.getPendingRetryCount());

        long deadLetterCount = recoveryService.getDeadLetterCount();

        if (deadLetterCount > 10) {
            return Health.down()
                    .withDetails(details)
                    .withDetail("reason", "Too many failed ingestions in dead letter queue")
                    .build();
        }

        return Health.up().withDetails(details).build();
    }

    @GetMapping("/status")
    @Operation(summary = "Get application status", description = "Get detailed application health status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("deadLetterCount", recoveryService.getDeadLetterCount());
        status.put("pendingRetryCount", recoveryService.getPendingRetryCount());
        status.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(status);
    }
}
