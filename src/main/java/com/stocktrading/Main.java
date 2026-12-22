package com.stocktrading;

import com.stocktrading.exceptions.GlobalExceptionHandler;
import com.stocktrading.models.Order;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.repository.StockRepository;
import com.stocktrading.repository.UserRepository;
import com.stocktrading.repository.impl.InMemoryStockRepository;
import com.stocktrading.repository.impl.InMemoryUserRepository;
import com.stocktrading.services.StockService;
import com.stocktrading.services.AuthService;
import com.stocktrading.services.UserService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private final static UserRepository userRepository = new InMemoryUserRepository();
    private final static StockRepository stockRepository = new InMemoryStockRepository();

    private final static AuthService authService = new AuthService(userRepository);
    private final static StockService stockService = new StockService(stockRepository);
    private final static UserService userService = new UserService(userRepository);

    public static BigDecimal getPrice(Stock stock) {
        return BigDecimal.valueOf(50);
    }

    public static void initializeStocks() {
        try {
            Stock reliance = new Stock("RE", "Reliance", "PETROLEUM");
            Stock tcs = new Stock("TCS", "Tata Consultation Services", "TECHNOLOGY");
            Stock infosys = new Stock("INF", "Infosys", "TECHNOLOGY");

            stockService.addStock(reliance);
            stockService.addStock(tcs);
            stockService.addStock(infosys);
        } catch(Exception ex) {
            GlobalExceptionHandler.handleException(ex);
        }
    }

    public static void loggedInUserFunction() {
        while (true) {
            try {
                System.out.println("""
                        1. View available Stocks
                        2. View your stocks
                        3. View funds
                        4. View your Orders
                        5. Buy stock
                        6. Sell stock
                        7. add funds
                        8. Main menu
                    """);

                System.out.print("Enter your choice: ");
                Scanner scanner = new Scanner(System.in);
                int choice = scanner.nextInt();

                List<Stock> stockList = stockService.getStockList();

                if (choice == 1) {
                    for (Stock stock : stockList) {
                        System.out.println(stock + ", Price: " + getPrice(stock));
                    }
                }

                else if (choice == 2) {
                    Map<Stock, StockEntry> stocks = userService.getHoldings();
                    for (Stock stock : stocks.keySet()) {
                        System.out.println(stock + ", details: " + stocks.get(stock));
                    }
                }

                else if(choice == 3) {
                    BigDecimal funds = userService.getFunds();
                    System.out.println("Funds: " + funds);
                }

                else if (choice == 4) {
                    List<Order> orders = userService.getOrders();
                    for (Order order : orders) {
                        System.out.println(order);
                    }
                }

                else if (choice == 5) {
                    System.out.print("Type the stock symbol: ");
                    String stockSymbol = scanner.next();
                    boolean check = false;

                    for (Stock stock : stockList) {
                        if (stock.getStockSymbol().equals(stockSymbol)) {
                            System.out.print("Enter quantity: ");
                            int  quantity = scanner.nextInt();
                            userService.buyStock(stock, quantity);
                            check = true;
                            break;
                        }
                    }

                    if (!check) {
                        throw new IllegalArgumentException("Invalid stock symbol");
                    }
                }

                else if(choice == 6) {
                    System.out.print("Type the stock symbol: ");
                    String stockSymbol = scanner.next();
                    boolean check = false;

                    for (Stock stock : stockList) {
                        if (stock.getStockSymbol().equals(stockSymbol)) {
                            System.out.print("Enter quantity: ");
                            int  quantity = scanner.nextInt();
                            userService.sellStock(stock, quantity);
                            check = true;
                            break;
                        }
                    }

                    if (!check) {
                        throw new IllegalArgumentException("Invalid stock symbol");
                    }
                }

                else if (choice == 7) {
                    System.out.print("Enter amount to add to funds: ");
                    BigDecimal newFunds = scanner.nextBigDecimal();
                    userService.addFunds(newFunds);
                }

                else if (choice == 8) {
                    break;
                }

                else {
                    throw new IllegalArgumentException("Invalid choice");
                }
            } catch (Exception ex) {
                GlobalExceptionHandler.handleException(ex);
            }

            System.out.println();
        }
    }

    public static void main(String[] args) {
        initializeStocks();

        while (true) {
            try {
                System.out.println("""
                        1. Register
                        2. Login
                        3. Logout
                        4. Quit
                    """);

                System.out.print("Enter your choice: ");
                Scanner scanner = new Scanner(System.in);
                int choice = scanner.nextInt();

                if (choice == 1) {
                    System.out.print("Enter your username: ");
                    String username = scanner.next();
                    System.out.print("Enter your password: ");
                    String password = scanner.next();
                    String output = authService.register(username, password);
                    System.out.println(output);
                }

                else if (choice == 2) {
                    System.out.print("Enter your username: ");
                    String username = scanner.next();
                    System.out.print("Enter your password: ");
                    String password = scanner.next();
                    String output = authService.login(username, password);
                    System.out.println(output);
                }

                else if (choice == 3) {
                    String output = authService.logout();
                    System.out.println(output);
                }

                else if (choice == 4) {
                    System.exit(0);
                }

                if (authService.isLoggedIn()) {
                    System.out.println();
                    loggedInUserFunction();
                }

            } catch(Exception ex) {
                GlobalExceptionHandler.handleException(ex);
            }

            System.out.println();
        }
    }
}
