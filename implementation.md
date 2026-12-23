# Implementation & Architectural Decisions

This document captures how the Stock Trading CLI application is structured, what was implemented across each layer, the architectural decisions made during development and review, and known limitations for future iterations.

---

## 1. Layered Architecture

The codebase follows a clean separation of concerns:

```text
Main (CLI Presentation & Manual DI Wiring)
  └── Services (AuthService, UserService, OrderService, TransactionService, StockService)
        ├── SessionManager (active user context)
        ├── StockPriceManager (live simulated prices)
        └── Repositories (UserRepository, OrderRepository, TransactionRepository, StockRepository)
              └── Storage (UserStorage, OrderStorage, TransactionStorage → Json*Storage)
```

- **`models/`** — Domain entities and value objects (`User`, `Stock`, `StockEntry`, `Order`, `OrderType`, `Transaction`) plus payment providers (`PaymentProvider`, `CardPayment`, `UPIPayment`).
- **`repository/`** — Interfaces defining data access contracts; `repository/impl/` holds in-memory implementations.
- **`repository/storage/`** — Interfaces defining persistence contracts (`*Storage`); `repository/storage/impl/` holds Jackson-based JSON implementations (`JsonUserStorage`, `JsonOrderStorage`, `JsonTransactionStorage`).
- **`services/`** — Business logic, validation, and orchestration across repositories.
- **`stockprice/`** — Scheduled background price generation and CSV-backed price history (`StockPriceManager`, `StockPriceGenerator`, `StockPriceRepository`, `FileStockPriceRepository`).
- **`session/`** — Thread-safe lazy singleton (`SessionManager`) tracking the currently logged-in user.
- **`cli/`** — Terminal UI helper (`LiveStockSelector`) providing live-refreshing arrow-key menus in POSIX TTYs and numbered-list fallback for non-TTY consoles.
- **`exceptions/`** — Domain exceptions (`InsufficientFundsException`, `InsufficientStockException`, `UserAlreadyExistsException`) and `GlobalExceptionHandler`.

---

## 2. Key Architectural Decisions

### 2.1 Separating `Order` and `Transaction` from `User` (Foreign-Key Style)
- **Decision:** Keep `holdings` (`Map<Stock, StockEntry>`) on `User`, and extract `orders` and `transactions` into independent models carrying `UUID userId`, with their own repositories, JSON storage files, and services.
- **Rationale:**
  - `holdings` represents **current state** — it is small and needed on every buy/sell to validate owned quantity and update average purchase price.
  - `orders` and `transactions` are **append-only history** that grow indefinitely and are not needed for balance/holding mutations.
  - Mirroring a relational schema (`users.json`, `orders.json`, `transactions.json` linked by `userId`) keeps `User` lightweight and maps directly to how a Spring Boot + SQL database app would model `users`, `orders`, and `transactions` tables.

### 2.2 Separate `repository/storage/` Subpackage & Private Serialization DTOs
- **Decision:** Isolate file persistence behind `UserStorage`, `OrderStorage`, and `TransactionStorage` interfaces under `repository/storage/`, with Jackson implementations under `repository/storage/impl/`. Each `Json*Storage` class maps domain objects to/from private `*Data` DTO records.
- **Rationale:**
  - Keeps Jackson annotations, `ObjectMapper` configuration, and file I/O concerns out of domain models and repository logic.
  - Solves two JSON mapping issues cleanly: `Map<Stock, StockEntry>` is flattened into `List<HoldingData>` (since JSON keys must be strings), and the `PaymentProvider` interface is serialized as `"CARD"` / `"UPI"` strings.
  - Uses write-to-temp-file (`*.tmp`) followed by `Files.move(..., REPLACE_EXISTING, ATOMIC_MOVE)` (with fallback to `REPLACE_EXISTING`) so a crash mid-write cannot corrupt the primary JSON file.

### 2.3 Immutable Records for Value Objects & History
- **Decision:** Use Java `record`s for `Stock`, `StockEntry`, `Order`, and `Transaction`. Keep `User` as a mutable class with `equals`/`hashCode` based strictly on immutable `userId`.
- **Rationale:**
  - History records (`Order`, `Transaction`) and value objects (`Stock`, `StockEntry`) should not be mutated after creation.
  - `StockEntry.addShares()` and `StockEntry.reduceShares()` return new `StockEntry` instances rather than mutating fields in place.
  - `User` identity is based on `userId` (never mutable fields like `funds` or `holdings`) so equality/hashing stays consistent across collections and reloads.
  - `User.getHoldings()` returns `Map.copyOf(holdings)` and `InMemoryStockRepository.getStockList()` returns `List.copyOf(stocks)` to prevent callers from mutating internal collections.

### 2.4 Save-on-Normal-Exit & Single-Threaded User Repositories
- **Decision:** Persist `users`, `orders`, and `transactions` only on normal exit (`Main Menu → 5. Quit`), removing `persist()` from every mutation and removing `ConcurrentHashMap` / `synchronized (user)` from `InMemoryUserRepository`.
- **Rationale:**
  - The shutdown hook previously ran `userRepository.persist()` on a separate thread while `main` could mutate `User`, which created a potential race condition.
  - Removing persistence from the shutdown hook (keeping only `stockPriceManager.stop()` there) makes all user, order, and transaction operations strictly single-threaded, simplifying `InMemoryUserRepository` to use a plain `HashMap` without partial locking.
  - **Trade-off:** Exiting via `Ctrl+C` or force-kill does **not** save changes from that session. Only normal exit via option `5. Quit` writes the JSON files.

### 2.5 Strategy Pattern for Payments
- **Decision:** Model payment options through the `PaymentProvider` interface (`CardPayment`, `UPIPayment`).
- **Rationale:** `UserService.addFunds()` depends only on the interface, making it straightforward to add new payment methods without changing the fund-crediting logic.

### 2.6 Background Stock Price Simulation
- **Decision:** Use `ScheduledExecutorService` in `StockPriceManager` to run one `StockPriceGenerator` task per stock (initial delay 1s, period 5s), persisting every tick to `data/<symbol>_stock.txt` as `timestamp,price` CSV.
- **Rationale:**
  - Price history survives restarts by reading the latest valid line backwards via `RandomAccessFile`.
  - `FileStockPriceRepository` uses per-symbol locks (`ConcurrentHashMap<String, Object>`) so concurrent generator threads and CLI price reads don't clash on the same file.
  - `StockPriceManager` implements `AutoCloseable` and is stopped gracefully via the JVM shutdown hook and on Quit.

---

## 3. Data Files Schema (`data/`)

| File | Contents | Key Fields |
| :--- | :--- | :--- |
| `users.json` | User accounts & current holdings | `userId`, `username`, `password`, `funds`, `holdings[]` (`stock`, `averagePurchasePrice`, `quantity`) |
| `orders.json` | All buy/sell orders | `orderId`, `userId`, `orderType`, `stock`, `price`, `quantity`, `orderDate` |
| `transactions.json` | All add-funds transactions | `transactionId`, `userId`, `paymentProvider` (`CARD`/`UPI`), `amount`, `transactionTime` |
| `<symbol>_stock.txt` | Simulated price ticks (CSV) | `timestamp,price` |

---

## 4. Validation & Error Handling

- `AuthService` validates non-null username/password, throws `UserAlreadyExistsException` on duplicate registration, throws `"Incorrect username or password"` on failed login (avoiding username enumeration), and blocks register/login when already logged in.
- `SessionManager.login()` rejects `null` users.
- `UserService` validates positive amounts, non-null stock/payment provider, positive quantities, and positive prices before delegating to repositories.
- `InMemoryUserRepository` throws `InsufficientFundsException` on insufficient balance and `InsufficientStockException` on insufficient shares.
- `Main` catches runtime exceptions centrally via `GlobalExceptionHandler` so invalid input never crashes the CLI loop.

---
