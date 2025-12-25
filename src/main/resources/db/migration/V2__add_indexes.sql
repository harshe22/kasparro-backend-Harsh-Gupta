-- Add additional performance indexes
CREATE INDEX idx_crypto_prices_latest ON crypto_prices(cryptocurrency_id, timestamp DESC);
CREATE INDEX idx_crypto_prices_24h ON crypto_prices(timestamp);

-- Add index for trending queries (biggest price changes)
CREATE INDEX idx_crypto_prices_percent_change ON crypto_prices(percent_change_24h DESC NULLS LAST);

-- Add partial index for active cryptocurrencies
CREATE INDEX idx_active_cryptos ON cryptocurrencies(market_cap_rank) 
    WHERE is_active = true AND market_cap_rank IS NOT NULL;

-- Add index for historical data range queries
CREATE INDEX idx_historical_date_range ON crypto_historical_data(cryptocurrency_id, date DESC);
