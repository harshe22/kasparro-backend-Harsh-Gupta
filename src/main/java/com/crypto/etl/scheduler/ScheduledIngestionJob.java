package com.crypto.etl.scheduler;

import com.crypto.etl.service.DataIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "etl.ingestion.enabled", havingValue = "true", matchIfMissing = true)
public class ScheduledIngestionJob {

    private final DataIngestionService dataIngestionService;

    /**
     * Runs every 5 minutes to fetch latest price data
     */
    @Scheduled(cron = "${etl.ingestion.price-cron:0 */5 * * * ?}")
    public void scheduledPriceIngestion() {
        log.info("=== Starting scheduled price ingestion ===");

        try {
            dataIngestionService.ingestPriceData();
            log.info("=== Scheduled price ingestion completed successfully ===");
        } catch (Exception e) {
            log.error("=== Scheduled price ingestion failed ===", e);
        }
    }

    /**
     * Runs once daily at 2 AM to update cryptocurrency metadata
     */
    @Scheduled(cron = "${etl.ingestion.historical-cron:0 0 2 * * ?}")
    public void scheduledCryptocurrencyIngestion() {
        log.info("=== Starting scheduled cryptocurrency metadata ingestion ===");

        try {
            dataIngestionService.ingestCryptocurrencyData();
            log.info("=== Scheduled cryptocurrency ingestion completed successfully ===");
        } catch (Exception e) {
            log.error("=== Scheduled cryptocurrency ingestion failed ===", e);
        }
    }

    /**
     * Manual trigger for initial data load
     * Can be called via actuator endpoint or application startup
     */
    public void manualFullIngestion() {
        log.info("=== Starting manual full ingestion ===");

        try {
            dataIngestionService.ingestCryptocurrencyData();
            dataIngestionService.ingestPriceData();
            log.info("=== Manual full ingestion completed successfully ===");
        } catch (Exception e) {
            log.error("=== Manual full ingestion failed ===", e);
            throw new RuntimeException("Manual ingestion failed", e);
        }
    }
}
