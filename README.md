# Stock Trading CLI

A Java 17 command-line stock-trading simulator built with Maven. It demonstrates object-oriented design, Java collections, file-backed persistence, and scheduled background tasks. It is an educational simulation, not a brokerage or a source of real market prices.

## Features

- Register and log in to a local account.
- Browse available stocks and view a portfolio with holdings, available funds, live simulated prices, and unrealized profit or loss.
- Buy and sell shares, add funds, and review order history.
- Generate a simulated price for each stock every second using scheduled tasks. Prices are read from and appended to per-stock CSV files.
- Persist user accounts, balances, holdings, and orders in JSON.

The initial stock list is TCS, INFY, and RELIANCE. Prices are generated locally; they are not fetched from an exchange.

## Requirements

- JDK 17 or newer
- Maven (optional when using the included Maven Wrapper)

## Build

From the project root, run:

```shell
./mvnw clean package
```

On Windows, use `mvnw.cmd clean package`. Alternatively, if Maven is installed, run `mvn clean package`.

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

Register an account from the main menu, then log in to open the dashboard and place simulated orders. There are no preconfigured accounts.

## Local data

The application creates and updates files in `data/` relative to the working directory:

- `users.json` stores account details, funds, holdings, and order history.
- `<symbol>_stock.txt` stores timestamped price records in CSV format (for example, `tcs_stock.txt`). Existing price history is used when the application starts again.

Keep this directory if you want to retain the simulator's saved data. Do not edit these files while the application is running.

## Project layout

- Java source: `src/main/java/com/stocktrading`
- Maven configuration: `pom.xml`
- Runtime data: `data/`

## Class Diagram
![img.png](src/main/resources/class-diagram.png)