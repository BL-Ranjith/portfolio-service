# Portfolio Service (Spring Boot Microservice)

A Spring Boot 3.2.5 (Java 17) microservice for stock portfolio management, NSE Top 50 master data, real-time Yahoo Finance price tracking, Apache Kafka + SSE live price streaming, and Excel/CSV portfolio uploads (Use Cases **US3 – US7**).

---

## Tech Stack
- **Java 17**, **Spring Boot 3.2.5** (Web, Data JPA, Validation, Actuator)
- **MySQL** (`portfolio_db`) + **H2** (in-memory for tests)
- **Apache POI** (`.xls` / `.xlsx` parsing) + CSV upload
- **Apache Kafka** + **Server-Sent Events (SSE)** for real-time price streaming
- **Spring Cloud Netflix Eureka Client** (service discovery)
- **SpringDoc OpenAPI / Swagger UI**
- **JUnit 5**, **Mockito**, **JaCoCo** code coverage

---

## Architecture & Microservice Integration
- **`user-service` (`8082`)**: Handles user registration, login, Google OAuth2, and JWT authentication.
- **`portfolio-service` (`8083`)**: Validates user identity via `UserServiceClient` (`Authorization: Bearer <token>` or `X-User-Id` header) and manages stock master data, live market prices, and user holdings in `portfolio_db`.

---

## Project Structure

```text
portfolio-service/
├── pom.xml
├── sample_portfolio.csv
├── sample_portfolio.xlsx
├── HOW_IT_WORKS_TANGLISH.md
└── src/
    ├── main/
    │   ├── java/com/portfolio/
    │   │   ├── PortfolioServiceApplication.java
    │   │   ├── client/
    │   │   │   └── UserServiceClient.java
    │   │   ├── config/
    │   │   │   ├── CorsConfig.java
    │   │   │   ├── KafkaConfig.java
    │   │   │   └── StockDataInitializer.java
    │   │   ├── controller/
    │   │   │   ├── PortfolioController.java
    │   │   │   └── StockController.java
    │   │   ├── dto/
    │   │   │   ├── ExcelUploadResponse.java
    │   │   │   ├── HoldingRequest.java
    │   │   │   ├── HoldingResponse.java
    │   │   │   ├── PortfolioSummaryResponse.java
    │   │   │   ├── StockPriceDto.java
    │   │   │   └── UpdateHoldingRequest.java
    │   │   ├── entity/
    │   │   │   ├── PortfolioHolding.java
    │   │   │   └── Stock.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── InvalidStockException.java
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   └── UnauthorizedException.java
    │   │   ├── kafka/
    │   │   │   ├── StockPriceKafkaConsumer.java
    │   │   │   └── StockPriceKafkaProducer.java
    │   │   ├── repository/
    │   │   │   ├── PortfolioHoldingRepository.java
    │   │   │   ├── PortfolioHoldingRepositoryImpl.java
    │   │   │   ├── StockRepository.java
    │   │   │   └── StockRepositoryImpl.java
    │   │   └── service/
    │   │       ├── ExcelUploadService.java
    │   │       ├── LivePriceFallbackScheduler.java
    │   │       ├── LivePriceStreamService.java
    │   │       ├── MarketPriceService.java
    │   │       ├── PortfolioService.java
    │   │       └── StockService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/com/portfolio/
        │   ├── client/UserServiceClientTest.java
        │   ├── controller/PortfolioControllerTest.java
        │   ├── kafka/StockPriceKafkaTest.java
        │   ├── repository/HibernateRepositoryTest.java
        │   └── service/
        │       ├── ExcelUploadServiceTest.java
        │       ├── PortfolioServiceTest.java
        │       └── StockServiceTest.java
        └── resources/
            └── application-test.properties
```

---

## REST API Endpoints

### Stocks & Live Prices (US3 & US4)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/stocks` | Get all seeded NSE Top 50 stocks |
| `GET` | `/api/stocks/search?q={query}` | Search stocks by ticker or company name |
| `GET` | `/api/stocks/prices` | Get live prices for NSE Top 50 stocks |
| `GET` | `/api/stocks/prices/stream` | SSE stream for real-time price updates |
| `GET` | `/api/stocks/{ticker}` | Get live price for a single stock |

### Portfolio Management (US5, US6 & US7)
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/portfolio/holdings` | Get user's holdings & live valuation summary |
| `POST` | `/api/portfolio/holdings` | Add a new stock holding |
| `PUT` | `/api/portfolio/holdings/{id}` | Update holding quantity / buy price |
| `DELETE` | `/api/portfolio/holdings/{id}` | Delete a single holding |
| `DELETE` | `/api/portfolio/holdings` | Delete all holdings for the user |
| `POST` | `/api/portfolio/upload` | Upload `.xls`, `.xlsx`, or `.csv` holdings (`conflictMode`: `ASK`, `OVERWRITE`, `ADD`, `SKIP`) |

---

## Running Locally

```powershell
mvn spring-boot:run
```

- **Swagger UI**: `http://localhost:8083/swagger-ui.html`
- **Health Check**: `http://localhost:8083/actuator/health`
- **Unit Tests & JaCoCo Coverage**: `mvn clean test` (report at `target/site/jacoco/index.html`)

---

## Branching Strategy
- `main` — Project documentation & overview
- `hotfix` — Production hotfix skeleton branch
- `stage` — Staging skeleton branch
- `QA` — QA skeleton branch
- `dev` — Development integration skeleton branch
- `dev1-feature` — Complete working `portfolio-service` implementation
- `dev2-feature` — Feature 2 skeleton branch
