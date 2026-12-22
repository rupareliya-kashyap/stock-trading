# Stock Trading

A Java stockEntry-trading application built with Maven.

'''
StockTrading
Features:
Users can login to the system with their username and password.
Users can view their portfolio. 
Portfolio should include a list of stocks and available funds.
There should be a functionality to increase available funds.
Stock entry should include stock details like stock symbol, stock category.
Application should have some pre-existing stock entries that users can trade.
Users can buy/sell stock. 
Users can view transaction history. 
Where each transaction entry should include stock details (Stock entity), transaction type (Buy/Sell) and quantity of stocks.
Stock prices should be updated each second with use of multithreading and write stock prices to file.
For example, There are 3 stocks tcs, infosys and reliance. So 3 files will be created tcs_stock_values.txt, infosys_stock_values.txt, reliance_stock_values.txt. Store stock data for each second since you start the application.
When a user executes a buy/sell transaction, stock price should be fetched from the stock's respected file. 

Implement the above problem statement with a Java CLI based application. Your solution contains the use of Java Collections and OOPs concepts (wherever possible).
'''


## Requirements

- JDK 17 or newer
- Apache Maven 3.6.3 or newer

## Build

```shell
mvn clean package
```

## Run

```shell
java -jar target/stockEntry-trading-1.0-SNAPSHOT.jar
```

Java source files are under `src/main/java` and use the `com.stocktrading` package namespace.