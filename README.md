# Crypto ETL System

A production-grade backend system that ingests cryptocurrency data from multiple sources (CoinPaprika and CoinGecko APIs), stores it in PostgreSQL, and exposes REST APIs for data access. Built with Spring Boot, featuring robust error handling, recovery mechanisms, and full Docker containerization.

## 🏗️ Architecture

```mermaid
graph TB
    subgraph "External APIs"
        CP[CoinPaprika API]
        CG[CoinGecko API]
    end
    
    subgraph "Application Layer"
        SC[Scheduled Jobs]
        API[REST API Controllers]
        SVC[Service Layer]
        REPO[Repository Layer]
    end
    
    subgraph "Resilience Layer"
        CB[Circuit Breaker]
        RT[Retry Logic]
        RL[Rate Limiter]
        REC[Recovery Service]
    end
    
    subgraph "Data Layer"
        PG[(PostgreSQL)]
        RD[(Redis)]
    end
    
    SC --> SVC
    API --> SVC
    SVC --> CB
    CB --> RT
    RT --> RL
    RL --> CP
    RL --> CG
    SVC --> REPO
    REPO --> PG
    RL --> RD
    REC --> PG
    SC --> REC
```

## ✨ Features

- **Dual API Integration**: Fetches data from both CoinPaprika and CoinGecko for redundancy
- **Automated ETL Pipeline**: Scheduled jobs run every 5 minutes for price updates
- **Resilience Patterns**: Circuit breaker, retry logic, and rate limiting via Resilience4j
- **Error Recovery**: Automatic retry with exponential backoff and dead letter queue
- **REST API**: Comprehensive endpoints with pagination, filtering, and Swagger documentation
- **Docker Ready**: Complete containerization with Docker Compose
- **Production-Grade**: Health checks, logging, metrics, and monitoring
- **Database Migrations**: Flyway for version-controlled schema management

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.9+
- Docker and Docker Compose
- CoinPaprika API key ([Get it here](https://coinpaprika.com/api))
- CoinGecko API key (optional, free tier available)

## 🚀 Quick Start

### 1. Clone and Configure

```bash
cd "Backend Assignment"

# Copy environment template
cp .env.example .env

# Edit .env and add your API keys
notepad .env
```

### 2. Run with Docker Compose

```bash
# Build and start all services
docker-compose up --build

# Or run in detached mode
docker-compose up -d --build
```

The application will be available at:
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health

### 3. Verify Data Ingestion

Wait 5 minutes for the first scheduled ingestion, then check:

```bash
# Check logs
docker-compose logs -f app

# Query database
docker-compose exec postgres psql -U crypto_user -d crypto_db -c "SELECT COUNT(*) FROM cryptocurrencies;"
```

## 📡 API Endpoints

### Cryptocurrency Data

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/cryptocurrencies` | List all cryptocurrencies (paginated) |
| GET | `/api/v1/cryptocurrencies/{symbol}` | Get cryptocurrency details |
| GET | `/api/v1/cryptocurrencies/{symbol}/price` | Get latest price |
| GET | `/api/v1/cryptocurrencies/{symbol}/price/history` | Get price history |
| GET | `/api/v1/cryptocurrencies/top?limit=10` | Get top N cryptocurrencies |

### Health & Monitoring

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/actuator/health` | Application health status |
| GET | `/actuator/metrics` | Application metrics |
| GET | `/api/v1/health/status` | Custom health with ingestion stats |

### Example Requests

```bash
# Get top 10 cryptocurrencies
curl http://localhost:8080/api/v1/cryptocurrencies/top?limit=10

# Get Bitcoin details
curl http://localhost:8080/api/v1/cryptocurrencies/BTC

# Get Bitcoin current price
curl http://localhost:8080/api/v1/cryptocurrencies/BTC/price

# Get price history
curl "http://localhost:8080/api/v1/cryptocurrencies/BTC/price/history?startDate=2025-12-01T00:00:00&endDate=2025-12-24T23:59:59"

# List with pagination
curl "http://localhost:8080/api/v1/cryptocurrencies?page=0&size=20&sortBy=marketCapRank"
```

## 🗄️ Database Schema

### Tables

- **cryptocurrencies**: Cryptocurrency metadata (symbol, name, rank, etc.)
- **crypto_prices**: Real-time price snapshots from both APIs
- **crypto_historical_data**: Daily OHLCV data
- **ingestion_failures**: Failed ingestion tracking for recovery

## ⚙️ Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | PostgreSQL host | localhost |
| `DB_PORT` | PostgreSQL port | 5432 |
| `DB_NAME` | Database name | crypto_db |
| `DB_USERNAME` | Database user | crypto_user |
| `DB_PASSWORD` | Database password | - |
| `REDIS_HOST` | Redis host | localhost |
| `REDIS_PORT` | Redis port | 6379 |
| `COINPAPRIKA_API_KEY` | CoinPaprika API key | - |
| `COINGECKO_API_KEY` | CoinGecko API key | - |
| `SERVER_PORT` | Application port | 8080 |

### ETL Configuration

Edit `src/main/resources/application.yml`:

```yaml
etl:
  ingestion:
    enabled: true
    price-cron: "0 */5 * * * ?"  # Every 5 minutes
    historical-cron: "0 0 2 * * ?"  # Daily at 2 AM
    top-coins-limit: 100
    batch-size: 50
```

## 🧪 Testing

### Run Unit Tests

```bash
mvn test
```

### Run Integration Tests

```bash
mvn verify -P integration-tests
```

### Manual Testing

```bash
# Start services
docker-compose up -d

# Wait for application to be ready
docker-compose logs -f app | grep "Started CryptoEtlApplication"

# Test endpoints
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/v1/cryptocurrencies/top?limit=5
```

## 🔧 Development

### Run Locally (without Docker)

```bash
# Start PostgreSQL and Redis
docker-compose up postgres redis -d

# Set environment variables
export DB_HOST=localhost
export COINPAPRIKA_API_KEY=your_key
export COINGECKO_API_KEY=your_key

# Run application
mvn spring-boot:run
```

### Build JAR

```bash
mvn clean package
java -jar target/crypto-etl-system-1.0.0.jar
```

## 📊 Monitoring

### Application Logs

```bash
# View all logs
docker-compose logs -f

# View app logs only
docker-compose logs -f app

# View last 100 lines
docker-compose logs --tail=100 app
```

### Database Queries

```bash
# Connect to PostgreSQL
docker-compose exec postgres psql -U crypto_user -d crypto_db

# Useful queries
SELECT COUNT(*) FROM cryptocurrencies WHERE is_active = true;
SELECT COUNT(*) FROM crypto_prices;
SELECT * FROM ingestion_failures WHERE status = 'DEAD_LETTER';
```

## 🛠️ Troubleshooting

### Issue: No data being ingested

**Solution**: Check API keys are set correctly in `.env` file and restart:
```bash
docker-compose down
docker-compose up -d
```

### Issue: Database connection errors

**Solution**: Ensure PostgreSQL is healthy:
```bash
docker-compose ps
docker-compose logs postgres
```

### Issue: Circuit breaker open

**Solution**: Check external API status and wait for automatic recovery:
```bash
curl http://localhost:8080/actuator/health
```

## 📁 Project Structure

```
Backend Assignment/
├── src/
│   ├── main/
│   │   ├── java/com/crypto/etl/
│   │   │   ├── client/          # API clients
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/             # Data transfer objects
│   │   │   ├── exception/       # Exception handlers
│   │   │   ├── model/           # JPA entities
│   │   │   ├── repository/      # Data repositories
│   │   │   ├── scheduler/       # Scheduled jobs
│   │   │   └── service/         # Business logic
│   │   └── resources/
│   │       ├── application.yml  # Configuration
│   │       └── db/migration/    # Flyway migrations
│   └── test/                    # Test files
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## 🔐 Security Considerations

- Non-root user in Docker container
- API keys via environment variables (never committed)
- Database credentials externalized
- Input validation on all endpoints
- Rate limiting to prevent abuse

## 📈 Performance

- Connection pooling (HikariCP)
- Database indexes on frequently queried fields
- Redis caching for rate limiting
- Batch processing for bulk operations
- Optimized queries with JPA

## 🚦 CI/CD Ready

The project is ready for CI/CD integration:
- Maven build automation
- Docker containerization
- Health check endpoints
- Testcontainers for integration tests

## 📝 License

This project is created for educational/assignment purposes.

## 👥 Author

Created as part of Backend & ETL Systems assignment.

---

**Need Help?** Check the Swagger documentation at http://localhost:8080/swagger-ui.html when the application is running.
