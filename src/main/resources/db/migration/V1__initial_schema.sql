-- Create cryptocurrencies table
CREATE TABLE cryptocurrencies (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    coin_id VARCHAR(100),
    market_cap_rank INTEGER,
    description VARCHAR(1000),
    logo_url VARCHAR(500),
    website_url VARCHAR(500),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cryptocurrencies_symbol ON cryptocurrencies(symbol);
CREATE INDEX idx_cryptocurrencies_rank ON cryptocurrencies(market_cap_rank) WHERE is_active = true;

-- Create crypto_prices table
CREATE TABLE crypto_prices (
    id BIGSERIAL PRIMARY KEY,
    cryptocurrency_id BIGINT NOT NULL REFERENCES cryptocurrencies(id) ON DELETE CASCADE,
    price_usd DECIMAL(20, 8) NOT NULL,
    market_cap_usd DECIMAL(25, 2),
    volume_24h_usd DECIMAL(25, 2),
    circulating_supply DECIMAL(25, 2),
    total_supply DECIMAL(25, 2),
    max_supply DECIMAL(25, 2),
    percent_change_1h DECIMAL(10, 4),
    percent_change_24h DECIMAL(10, 4),
    percent_change_7d DECIMAL(10, 4),
    data_source VARCHAR(20) NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    CONSTRAINT uq_crypto_price_timestamp_source UNIQUE (cryptocurrency_id, timestamp, data_source)
);

CREATE INDEX idx_crypto_timestamp ON crypto_prices(cryptocurrency_id, timestamp);
CREATE INDEX idx_timestamp ON crypto_prices(timestamp);

-- Create crypto_historical_data table
CREATE TABLE crypto_historical_data (
    id BIGSERIAL PRIMARY KEY,
    cryptocurrency_id BIGINT NOT NULL REFERENCES cryptocurrencies(id) ON DELETE CASCADE,
    date DATE NOT NULL,
    open DECIMAL(20, 8) NOT NULL,
    high DECIMAL(20, 8) NOT NULL,
    low DECIMAL(20, 8) NOT NULL,
    close DECIMAL(20, 8) NOT NULL,
    volume DECIMAL(25, 2) NOT NULL,
    market_cap DECIMAL(25, 2),
    CONSTRAINT uq_crypto_historical_date UNIQUE (cryptocurrency_id, date)
);

CREATE INDEX idx_crypto_date ON crypto_historical_data(cryptocurrency_id, date);
CREATE INDEX idx_date ON crypto_historical_data(date);

-- Create ingestion_failures table
CREATE TABLE ingestion_failures (
    id BIGSERIAL PRIMARY KEY,
    ingestion_type VARCHAR(50) NOT NULL,
    target_identifier VARCHAR(100),
    error_message VARCHAR(2000),
    stack_trace TEXT,
    retry_count INTEGER NOT NULL DEFAULT 0,
    max_retries INTEGER NOT NULL DEFAULT 3,
    failed_at TIMESTAMP NOT NULL,
    next_retry_at TIMESTAMP,
    resolved_at TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    CHECK (status IN ('PENDING', 'RETRYING', 'RESOLVED', 'DEAD_LETTER'))
);

CREATE INDEX idx_failure_timestamp ON ingestion_failures(failed_at);
CREATE INDEX idx_retry_status ON ingestion_failures(retry_count, next_retry_at);
CREATE INDEX idx_status ON ingestion_failures(status);

-- Add comments for documentation
COMMENT ON TABLE cryptocurrencies IS 'Stores cryptocurrency metadata and information';
COMMENT ON TABLE crypto_prices IS 'Stores real-time price snapshots from multiple sources';
COMMENT ON TABLE crypto_historical_data IS 'Stores daily OHLCV historical data';
COMMENT ON TABLE ingestion_failures IS 'Tracks failed ingestion attempts for recovery';
