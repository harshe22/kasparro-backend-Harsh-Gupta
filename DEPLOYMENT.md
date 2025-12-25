# Deployment Guide

## Step 1: Get Your API Keys

### CoinPaprika
1. Go to https://coinpaprika.com/api/panel/
2. Copy your API key from the dashboard

### CoinGecko
1. Go to https://www.coingecko.com/en/api/pricing
2. If using free tier, you may not need a key
3. If you have a key, copy it

## Step 2: Configure Environment

Create a `.env` file with your keys:

```env
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=crypto_db
DB_USERNAME=crypto_user
DB_PASSWORD=crypto_secure_password_123

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# Server Configuration
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=prod

# External API Keys - ADD YOUR KEYS HERE
COINPAPRIKA_API_KEY=YOUR_COINPAPRIKA_KEY_HERE
COINGECKO_API_KEY=YOUR_COINGECKO_KEY_HERE

# ETL Configuration
ETL_INGESTION_ENABLED=true
ETL_TOP_COINS_LIMIT=100
```

## Step 3: Deploy with Docker

```bash
docker-compose up --build
```

## Step 4: Verify Deployment

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
