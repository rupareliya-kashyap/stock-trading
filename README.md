# Stock Trading CLI

A Java 17 command-line stock-trading simulator built with Maven. It demonstrates layered architecture, object-oriented design, Java records and collections, file-backed JSON/CSV persistence, and scheduled background tasks. It is an educational simulation, not a brokerage or a source of real market prices.

## Features

- Register and log in to a local account (with session management).
- Browse available stocks and view a live-refreshing portfolio with holdings, available funds, simulated prices, and unrealized profit or loss.
- Buy and sell shares using an interactive arrow-key CLI selector (with automatic numbered-list fallback in non-TTY consoles such as IDE run panes).
- Add funds via simulated **Card** or **UPI** payment providers and view fund transaction history.
- View buy/sell order history per user.
- Generate simulated prices for each stock in the background (initial delay 1s, updated every 5s) using `ScheduledExecutorService`, persisted to per-stock CSV files.
- Persist users (with current holdings), orders, and fund transactions in separate JSON files using atomic temp-file replacement.

The initial stock list is `TCS`, `INFY`, and `RELIANCE`. Prices are generated locally; they are not fetched from an exchange.

## Requirements

- JDK 17 or newer
- Maven (optional when using the included Maven Wrapper)

## Build

From the project root, run:

```shell
./mvnw clean package
```

On Windows, use `mvnw.cmd clean package`. Alternatively, if Maven is installed globally, run `mvn clean package`.

## Run

Because the project uses Jackson for JSON persistence and builds a standard (thin) JAR, run it with the Maven dependency classpath from the project root:

On macOS/Linux (using Maven Wrapper):

```shell
./mvnw -q compile && java -cp "target/classes:$(./mvnw -q dependency:build-classpath -Dmdep.outputFile=/dev/stdout)" com.stocktrading.Main
```

Or if Maven is installed globally:

```shell
mvn -q compile && java -cp "target/classes:$(mvn -q dependency:build-classpath -Dmdep.outputFile=/dev/stdout)" com.stocktrading.Main
```

On Windows (PowerShell):

```powershell
.\mvnw.cmd -q compile
$cp = .\mvnw.cmd -q dependency:build-classpath -Dmdep.outputFile=/dev/stdout
java -cp "target/classes;$cp" com.stocktrading.Main
```

Register an account from the main menu, then log in to open the dashboard and place simulated orders.

> **Saving data:** Account, order, and transaction changes are held in memory during the session and written to disk when you exit normally via **Main Menu → 5. Quit**. Exiting with `Ctrl+C` or closing the terminal stops the price generator cleanly but does **not** persist unsaved changes from that session.

## Local data

The application creates and updates files in `data/` relative to the working directory:

- `users.json` — account details, funds balance, and current holdings.
- `orders.json` — buy/sell order history linked by `userId`.
- `transactions.json` — add-funds transaction history linked by `userId`.
- `<symbol>_stock.txt` — timestamped simulated price records in CSV format (for example, `tcs_stock.txt`). Existing price history is resumed when the application starts again.

Keep this directory if you want to retain saved data. Do not edit these files while the application is running.

## Project layout

```text
src/main/java/com/stocktrading/
├── Main.java                       # CLI entry point, menus, and dependency wiring
├── cli/                            # Live-refreshing terminal UI selector
├── exceptions/                     # Custom exceptions & global handler
├── models/                         # Domain models (User, Stock, Order, Transaction, ...)
│   └── payments/                   # PaymentProvider strategy & Card/UPI implementations
├── repository/                     # Repository interfaces (User, Order, Transaction, Stock)
│   ├── impl/                       # In-memory repository implementations
│   └── storage/                    # Persistence interfaces (*Storage)
│       └── impl/                   # Jackson JSON storage implementations
├── services/                       # Business logic (Auth, User, Order, Transaction, Stock)
├── session/                        # Singleton SessionManager
└── stockprice/                     # Background price generator & CSV price repository
```

For architectural decisions, persistence details, and design trade-offs, see [implementation.md](implementation.md).

## Class Diagram

![Class Diagram](src/main/resources/class-diagram.png)
