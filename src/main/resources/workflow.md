# Portfolio Service — Complete Tanglish Guide (US3 to US7)

Indha file-la `portfolio-service` eppadi work aagudhu, ovvoru file-um enna pannudhu, MySQL DB-la data eppadi store aagudhu, and Postman / Swagger-la eppadi test pannanum nu full-aa explain panni irukken.

---

## 1. Overall Architecture (Rendu Microservice Eppadi Connect Aagudhu?)

Namma app-la 2 separate Spring Boot microservices irukku:

1. **`user-service` (Port `8082`)**
    - User Registration, Login, Google OAuth2, JWT Token generation ellam inga dhaan nadakkum.
    - Database: `user_db` (MySQL).
2. **`portfolio-service` (Port `8083`)** *(Indha project)*
    - Stocks master list, NSE 50 live prices, Excel upload, Portfolio add/update/delete, Real-time Profit/Loss calculation ellam inga nadakkum.
    - Database: `portfolio_db` (MySQL).

### Rendu Service Eppadi Pesikkum?
- User mudhalla `user-service` (`:8082`)-la login pannuvaanga.
- Adhukku appuram, portfolio requests (`:8083/api/portfolio/...`) anuppum podhu, **`X-User-Id`** header-la andha user-oda email/username anuppuvom (e.g. `X-User-Id: ranji@gmail.com`).
- API Gateway / Frontend indha `X-User-Id` header pass pannum; adha vachu `portfolio-service` andha user-oda portfolio-va mattum fetch/save pannum.
- Header illaama direct-aa Swagger-la test pannina, default-aa `"default-user"` nu eduthukkum.

---

## 2. Project Folder Structure (Ovvoru File Enna Pannudhu?)

| Folder / File | Enna Work Pannudhu? |
|---|---|
| `PortfolioServiceApplication.java` | Spring Boot app-a start panra main entry point. |
| `application.properties` | Port `8083`, app name, Eureka config, Swagger config, File upload limit (5MB). |
| `application-dev.properties` | Local MySQL username (`root`), password (`Admin`), DB URL (`portfolio_db`). |
| `config/StockDataInitializer.java` | App start aagum podhu `stocks` table empty-aa irundha, **50 NSE Top stocks**-a automatic-aa insert pannum. |
| `config/CorsConfig.java` | Frontend (React / browser) veroru port-la irundhu (`5173` / `3000`) indha backend-a call panna allow pannum. |
| `entity/Stock.java` | `stocks` MySQL table structure (`id`, `ticker_symbol`, `company_name`, `exchange`, `sector`). |
| `entity/PortfolioHolding.java` | `holdings` MySQL table structure (`id`, `user_id`, `stock_id`, `quantity`, `buy_price`, `created_at`, `updated_at`). |
| `repository/StockRepository.java` | `stocks` table-la search/find panra JPA queries. |
| `repository/PortfolioHoldingRepository.java` | `holdings` table-la user-oda stocks-a save, update, delete panra JPA queries. |
| `dto/*` | Request & Response JSON format classes (`HoldingRequest`, `HoldingResponse`, `PortfolioSummaryResponse`, `StockPriceDto`, `ExcelUploadResponse`, `UpdateHoldingRequest`). |
| `service/MarketPriceService.java` | Yahoo Finance API (`{TICKER}.NS`) call panni live stock price eduthu varum (60 seconds cache + offline fallback). |
| `service/StockService.java` | Stocks list, search, valid stock check, NSE 50 live prices eduthu tharum. |
| `service/PortfolioService.java` | Holding add/update/delete + Java Stream API vachu total invested, current value, gain/loss, % change calculate pannum. |
| `service/ExcelUploadService.java` | Apache POI vachu `.xls` / `.xlsx` Excel file read panni, valid stock check panni, conflict irundha user consent kekkum. |
| `controller/StockController.java` | `/api/stocks/...` REST endpoints. |
| `controller/PortfolioController.java` | `/api/portfolio/...` REST endpoints. |
| `exception/GlobalExceptionHandler.java` | Error vandha clean JSON error message (`400`, `404`, `500`) return pannum. |

---

## 3. Use Case by Use Case Flow (US3 to US7)

### US3: Home Page NSE Top 50 Live Ticker
- **Endpoint**: `GET /api/stocks/prices`
- **Flow**:
    1. `StockController.getNse50Prices()` -> `StockService.getNse50LivePrices()` call pannum.
    2. `stocks` table-la irukura 50 NSE stocks-kum `MarketPriceService.getLivePrice(stock)` call pannum.
    3. Yahoo Finance (`https://query1.finance.yahoo.com/v8/finance/chart/RELIANCE.NS`) kitta irundhu live price + previous close eduthu `change` & `changePercent` calculate pannum.
    4. Same stock-a 60 seconds-kulla thirumba ketta, cache-la irundhe fast-aa tharum. Internet illana fallback price tharum (app crash aagaadhu).

### US4: Valid Stock Master List
- **Endpoints**:
    - `GET /api/stocks` — Ellaa 50 stocks-um varum.
    - `GET /api/stocks/search?q=TCS` — Company name or ticker symbol vachu search pannalaam.
    - `GET /api/stocks/RELIANCE` — Oru stock-oda live price mattum paakkalaam.
- **How it works**: `StockDataInitializer` app start aagum podhe `RELIANCE`, `TCS`, `HDFCBANK`, `INFY` maadhiri 50 stocks-a `stocks` table-la pottudum. User enna stock add pannalum indha table-la irundha mattum dhaan allow pannum, illana `InvalidStockException` (400 Bad Request) varum.

### US5: Upload Portfolio via Excel (`.xls` / `.xlsx`)
- **Endpoint**: `POST /api/portfolio/upload` (Form-Data: `file`, optional `conflictMode`)
- **Excel Columns**:
    - Column A: Stock Ticker or Company Name (e.g., `RELIANCE`)
    - Column B: Quantity (e.g., `10`)
    - Column C: Buying Price (e.g., `2500.00`)
- **Flow**:
    1. `ExcelUploadService` Apache POI (`WorkbookFactory`) vachu Excel rows read pannum (first row header-aa irundha skip pannum).
    2. Ovvoru row-la irukura stock `stocks` table-la valid-aa nu check pannum. Invalid stock irundha `invalidEntries` list-la add pannidum.
    3. Already user kitta andha stock portfolio-la irundha **Conflict Handling**:
        - `conflictMode=ASK` (default): DB-la save pannaama `requiresConsent: true` + `conflicts` list return pannum (Frontend modal kaatta).
        - `conflictMode=OVERWRITE`: Pazhaya quantity & buy price-a pudhusa maathidum.
        - `conflictMode=ADD`: Pazhaya quantity + pudhu quantity add panni, weighted average buy price calculate pannum.
        - `conflictMode=SKIP`: Existing stock-a touch pannaama pudhu stocks-a mattum add pannum.

### US6: Create Portfolio (Oru Oru Stock-aa Add Panna)
- **Endpoint**: `POST /api/portfolio/holdings`
- **Header**: `X-User-Id: ranji@gmail.com`
- **Body**:
  ```json
  {
    "tickerSymbol": "RELIANCE",
    "quantity": 10,
    "buyPrice": 2400.00
  }
  ```
- **Flow**:
    1. `StockService.resolveValidStock()` stock valid-aa nu check pannum.
    2. Already user kitta `RELIANCE` irundha quantity add panni weighted average price calculate pannum; illana pudhu row `holdings` table-la insert pannum.
    3. Live price eduthu `investedValue`, `currentValue`, `gainLoss`, `gainLossPercent` calculate panni return pannum.

### US7: Manage Portfolio (View, Update, Delete)
- **View All + Valuation Summary**: `GET /api/portfolio/holdings`
    - Java 8 **Stream API** vachu ovvoru holding-kum:
        - `investedValue = buyPrice * quantity`
        - `currentValue = currentPrice * quantity`
        - `gainLoss = (currentPrice - buyPrice) * quantity`
        - `gainLossPercent = (gainLoss / investedValue) * 100`
    - Ellaa stocks-oda total sum panni `totalInvestedValue`, `totalCurrentValue`, `totalGainLoss`, `totalGainLossPercent` tharum.
- **Update Holding**: `PUT /api/portfolio/holdings/{id}`
    - Body: `{"quantity": 20, "buyPrice": 2350.00}`
    - `@Transactional` use panni irukkom — edhaavadhu error vandha automatic-aa rollback aagidum.
- **Delete One Stock**: `DELETE /api/portfolio/holdings/{id}`
- **Delete All Stocks**: `DELETE /api/portfolio/holdings`

---

## 4. Eppadi Run & Test Pannanum?

### Step 1: Run Service
IntelliJ-la `PortfolioServiceApplication.java` run pannunga, illa terminal-la:
```powershell
cd c:\Java_project\portfolio-service
mvn spring-boot:run
```

### Step 2: Browser / Swagger UI Test
Browser-la indha link open pannunga:
- **Swagger UI**: `http://localhost:8083/swagger-ui.html`
- **Health Check**: `http://localhost:8083/actuator/health`
- **All Stocks**: `http://localhost:8083/api/stocks`

### Step 3: Unit Tests & Code Coverage Check
```powershell
mvn clean test
```
- Ellaa 18 unit tests-um pass aagum.
- JaCoCo code coverage report inga generate aagum: `target/site/jacoco/index.html` (browser-la open panni paakkalaam).
