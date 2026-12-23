package com.stocktrading;

import com.stocktrading.cli.LiveStockSelector;
import com.stocktrading.exceptions.GlobalExceptionHandler;
import com.stocktrading.models.Order;
import com.stocktrading.models.Stock;
import com.stocktrading.models.StockEntry;
import com.stocktrading.models.Transaction;
import com.stocktrading.models.payments.CardPayment;
import com.stocktrading.models.payments.PaymentProvider;
import com.stocktrading.models.payments.UPIPayment;
import com.stocktrading.repository.OrderRepository;
import com.stocktrading.repository.StockRepository;
import com.stocktrading.repository.TransactionRepository;
import com.stocktrading.repository.impl.InMemoryOrderRepository;
import com.stocktrading.repository.impl.InMemoryStockRepository;
import com.stocktrading.repository.impl.InMemoryTransactionRepository;
import com.stocktrading.repository.impl.InMemoryUserRepository;
import com.stocktrading.repository.storage.impl.JsonOrderStorage;
import com.stocktrading.repository.storage.impl.JsonTransactionStorage;
import com.stocktrading.repository.storage.impl.JsonUserStorage;
import com.stocktrading.services.AuthService;
import com.stocktrading.services.OrderService;
import com.stocktrading.services.StockService;
import com.stocktrading.services.TransactionService;
import com.stocktrading.services.UserService;
import com.stocktrading.stockprice.FileStockPriceRepository;
import com.stocktrading.stockprice.StockPriceManager;
import com.stocktrading.stockprice.StockPriceRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final InMemoryUserRepository userRepository = new InMemoryUserRepository(new JsonUserStorage(Path.of("data", "users.json")));
    private static final OrderRepository orderRepository = new InMemoryOrderRepository(new JsonOrderStorage(Path.of("data", "orders.json")));
    private static final TransactionRepository transactionRepository = new InMemoryTransactionRepository(new JsonTransactionStorage(Path.of("data", "transactions.json")));
    private static final StockRepository stockRepository = new InMemoryStockRepository();

    private static final AuthService authService = new AuthService(userRepository);
    private static final OrderService orderService = new OrderService(orderRepository);
    private static final TransactionService transactionService = new TransactionService(transactionRepository);
    private static final StockService stockService = new StockService(stockRepository);

    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static StockPriceManager stockPriceManager;
    private static UserService userService;

    public static void initializeStocks() {
        try {
            List<Stock> stocks = List.of(
                    new Stock("TCS", "Tata Consultancy Services", "IT"),
                    new Stock("INFY", "Infosys", "IT"),
                    new Stock("RELIANCE", "Reliance Industries", "ENERGY")
            );

            for (Stock stock : stocks) {
                stockService.addStock(stock);
            }

            Map<String, BigDecimal> initialPrices = Map.of(
                    "TCS", new BigDecimal("3200.00"),
                    "INFY", new BigDecimal("1500.00"),
                    "RELIANCE", new BigDecimal("1450.00")
            );

            StockPriceRepository priceRepository =
                    new FileStockPriceRepository(Path.of("data"));

            stockPriceManager = new StockPriceManager(stocks, initialPrices, priceRepository);
            userService = new UserService(userRepository, stockPriceManager, orderService, transactionService);

            stockPriceManager.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (stockPriceManager != null) {
                    stockPriceManager.stop();
                }
            }));
        } catch (Exception ex) {
            GlobalExceptionHandler.handleException(ex);
        }
    }

    public static void loggedInUserFunction() {
        while (true) {
            try {
                String username = userService.getCurrentUser().getUsername();
                BigDecimal currentFunds = userService.getFunds();

                System.out.println("========================================");
                System.out.printf("  DASHBOARD | User: %s | Funds: ₹%s%n",
                        username, formatMoney(currentFunds));
                System.out.println("========================================");
                System.out.println("""
                        1. View available stocks
                        2. View portfolio (holdings & funds)
                        3. View available funds
                        4. View order history
                        5. Buy stock
                        6. Sell stock
                        7. Add funds
                        8. View fund transactions
                        9. Clear screen
                        10. Return to main menu
                        """);

                Integer choice = readInt("Enter your choice (1-10): ");
                if (choice == null) {
                    continue;
                }

                switch (choice) {
                    case 1 -> handleViewAvailableStocks();
                    case 2 -> handleViewPortfolio();
                    case 3 -> handleViewFunds();
                    case 4 -> handleViewOrders();
                    case 5 -> handleBuyStock();
                    case 6 -> handleSellStock();
                    case 7 -> handleAddFunds();
                    case 8 -> handleViewTransactions();
                    case 9 -> {
                        LiveStockSelector.clearScreen();
                        continue;
                    }
                    case 10 -> {
                        System.out.println("Returning to main menu...");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please enter a number between 1 and 10.");
                }
            } catch (Exception ex) {
                GlobalExceptionHandler.handleException(ex);
            }

            System.out.println();
        }
    }

    private static void handleViewAvailableStocks() {
        List<Stock> stockList = stockService.getStockList();
        if (stockList.isEmpty()) {
            System.out.println("\nNo stocks are available right now.");
            return;
        }

        LiveStockSelector.displayLive(
                () -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append("--- Available Stocks (Live Prices) ---\n");
                    sb.append(String.format("%-10s | %-28s | %-10s | %12s%n",
                            "SYMBOL", "COMPANY", "CATEGORY", "PRICE (₹)"));
                    sb.append("-".repeat(70)).append("\n");
                    for (Stock stock : stockList) {
                        sb.append(String.format("%-10s | %-28s | %-10s | %12s%n",
                                stock.stockSymbol(),
                                stock.company(),
                                stock.category(),
                                formatMoney(userService.getCurrentPrice(stock))));
                    }
                    sb.append("-".repeat(70)).append("\n");
                    sb.append("\nPress any key (or Enter) to return to dashboard...");
                    return sb.toString();
                },
                scanner
        );
    }

    private static void handleViewPortfolio() {
        Map<Stock, StockEntry> holdings = userService.getHoldings();
        BigDecimal funds = userService.getFunds();

        if (holdings.isEmpty()) {
            System.out.println("\n--- Your Portfolio ---");
            System.out.println("You currently do not hold any stocks.");
            System.out.printf("Available Funds : ₹%s%n", formatMoney(funds));
            return;
        }

        LiveStockSelector.displayLive(
                () -> {
                    StringBuilder sb = new StringBuilder();
                    BigDecimal totalValue = BigDecimal.ZERO;
                    BigDecimal totalCost = BigDecimal.ZERO;

                    sb.append("--- Your Portfolio (Live Prices & P&L) ---\n");
                    sb.append(String.format("%-10s | %-10s | %6s | %12s | %12s | %12s%n",
                            "SYMBOL", "CATEGORY", "QTY", "AVG BUY (₹)", "LIVE (₹)", "P&L (₹)"));
                    sb.append("-".repeat(76)).append("\n");

                    for (Map.Entry<Stock, StockEntry> entry : holdings.entrySet()) {
                        Stock stock = entry.getKey();
                        StockEntry holding = entry.getValue();
                        BigDecimal livePrice = userService.getCurrentPrice(stock);
                        BigDecimal value = livePrice.multiply(BigDecimal.valueOf(holding.quantity()));
                        BigDecimal cost = holding.averagePurchasePrice().multiply(BigDecimal.valueOf(holding.quantity()));
                        BigDecimal pnl = value.subtract(cost);
                        totalValue = totalValue.add(value);
                        totalCost = totalCost.add(cost);

                        sb.append(String.format("%-10s | %-10s | %6d | %12s | %12s | %12s%n",
                                stock.stockSymbol(),
                                stock.category(),
                                holding.quantity(),
                                formatMoney(holding.averagePurchasePrice()),
                                formatMoney(livePrice),
                                formatMoney(pnl)));
                    }

                    BigDecimal totalPnl = totalValue.subtract(totalCost);
                    sb.append("-".repeat(76)).append("\n");
                    sb.append(String.format("Total Holdings Value : ₹%s%n", formatMoney(totalValue)));
                    sb.append(String.format("Total P&L            : ₹%s%n", formatMoney(totalPnl)));
                    sb.append(String.format("Available Funds      : ₹%s%n", formatMoney(funds)));
                    sb.append("\nPress any key (or Enter) to return to dashboard...");
                    return sb.toString();
                },
                scanner
        );
    }

    private static void handleViewFunds() {
        BigDecimal funds = userService.getFunds();
        System.out.printf("%nAvailable Funds: ₹%s%n", formatMoney(funds));
    }

    private static void handleViewOrders() {
        List<Order> orders = userService.getOrders();
        System.out.println("\n--- Order / Transaction History ---");
        if (orders.isEmpty()) {
            System.out.println("No orders placed yet.");
            return;
        }

        System.out.printf("%-5s | %-10s | %-10s | %5s | %11s | %12s | %-19s%n",
                "TYPE", "SYMBOL", "CATEGORY", "QTY", "PRICE (₹)", "TOTAL (₹)", "DATE");
        System.out.println("-".repeat(88));
        for (Order order : orders) {
            BigDecimal total = order.price().multiply(BigDecimal.valueOf(order.quantity()));
            System.out.printf("%-5s | %-10s | %-10s | %5d | %11s | %12s | %-19s%n",
                    order.orderType(),
                    order.stock().stockSymbol(),
                    order.stock().category(),
                    order.quantity(),
                    formatMoney(order.price()),
                    formatMoney(total),
                    order.orderDate().format(DATE_FORMATTER));
        }
    }

    private static void handleBuyStock() {
        List<Stock> stockList = stockService.getStockList();
        if (stockList.isEmpty()) {
            System.out.println("\nNo stocks are available to buy right now.");
            return;
        }

        int selectedIndex = LiveStockSelector.select(
                "Select a stock to BUY:",
                () -> {
                    List<String> rows = new ArrayList<>();
                    for (Stock stock : stockList) {
                        BigDecimal price = userService.getCurrentPrice(stock);
                        rows.add(String.format("%-10s | %-28s | %-8s | ₹%s",
                                stock.stockSymbol(),
                                stock.company(),
                                stock.category(),
                                formatMoney(price)));
                    }
                    return rows;
                },
                scanner
        );

        if (selectedIndex < 0) {
            System.out.println("Purchase cancelled.");
            return;
        }

        Stock selected = stockList.get(selectedIndex);
        BigDecimal latestPrice = userService.getCurrentPrice(selected);
        BigDecimal funds = userService.getFunds();

        System.out.println("\n--- Selected Stock Details ---");
        System.out.printf("Symbol          : %s%n", selected.stockSymbol());
        System.out.printf("Company         : %s%n", selected.company());
        System.out.printf("Category        : %s%n", selected.category());
        System.out.printf("Current Price   : ₹%s%n", formatMoney(latestPrice));
        System.out.printf("Available Funds : ₹%s%n", formatMoney(funds));

        Integer quantity = readInt("Enter quantity to buy (0 to cancel): ");
        if (quantity == null || quantity == 0) {
            System.out.println("Purchase cancelled.");
            return;
        }

        Order order = userService.buyStock(selected, quantity);
        BigDecimal totalCost = order.price().multiply(BigDecimal.valueOf(order.quantity()));

        System.out.println("\n✓ Purchase Successful!");
        System.out.printf("Order ID        : %s%n", order.orderId());
        System.out.printf("Stock           : %s (%s)%n", selected.stockSymbol(), selected.company());
        System.out.printf("Quantity Bought : %d%n", order.quantity());
        System.out.printf("Price per Share : ₹%s%n", formatMoney(order.price()));
        System.out.printf("Total Cost      : ₹%s%n", formatMoney(totalCost));
        System.out.printf("Remaining Funds : ₹%s%n", formatMoney(userService.getFunds()));
    }

    private static void handleSellStock() {
        Map<Stock, StockEntry> holdingsMap = userService.getHoldings();
        if (holdingsMap.isEmpty()) {
            System.out.println("\nYou do not have any stock holdings to sell.");
            return;
        }

        List<Map.Entry<Stock, StockEntry>> holdingList = new ArrayList<>(holdingsMap.entrySet());

        int selectedIndex = LiveStockSelector.select(
                "Select a holding to SELL:",
                () -> {
                    List<String> rows = new ArrayList<>();
                    for (Map.Entry<Stock, StockEntry> entry : holdingList) {
                        Stock stock = entry.getKey();
                        StockEntry holding = entry.getValue();
                        BigDecimal livePrice = userService.getCurrentPrice(stock);
                        rows.add(String.format("%-10s | Qty: %-5d | Avg Buy: ₹%-10s | Live: ₹%s",
                                stock.stockSymbol(),
                                holding.quantity(),
                                formatMoney(holding.averagePurchasePrice()),
                                formatMoney(livePrice)));
                    }
                    return rows;
                },
                scanner
        );

        if (selectedIndex < 0) {
            System.out.println("Sale cancelled.");
            return;
        }

        Map.Entry<Stock, StockEntry> selectedEntry = holdingList.get(selectedIndex);
        Stock selected = selectedEntry.getKey();
        StockEntry holding = selectedEntry.getValue();
        BigDecimal latestPrice = userService.getCurrentPrice(selected);

        System.out.println("\n--- Selected Holding Details ---");
        System.out.printf("Symbol          : %s%n", selected.stockSymbol());
        System.out.printf("Company         : %s%n", selected.company());
        System.out.printf("Category        : %s%n", selected.category());
        System.out.printf("Owned Quantity  : %d%n", holding.quantity());
        System.out.printf("Avg Buy Price   : ₹%s%n", formatMoney(holding.averagePurchasePrice()));
        System.out.printf("Current Price   : ₹%s%n", formatMoney(latestPrice));

        Integer quantity = readInt("Enter quantity to sell (0 to cancel): ");
        if (quantity == null || quantity == 0) {
            System.out.println("Sale cancelled.");
            return;
        }

        Order order = userService.sellStock(selected, quantity);
        BigDecimal totalProceeds = order.price().multiply(BigDecimal.valueOf(order.quantity()));

        System.out.println("\n✓ Sale Successful!");
        System.out.printf("Order ID        : %s%n", order.orderId());
        System.out.printf("Stock           : %s (%s)%n", selected.stockSymbol(), selected.company());
        System.out.printf("Quantity Sold   : %d%n", order.quantity());
        System.out.printf("Price per Share : ₹%s%n", formatMoney(order.price()));
        System.out.printf("Total Proceeds  : ₹%s%n", formatMoney(totalProceeds));
        System.out.printf("Updated Funds   : ₹%s%n", formatMoney(userService.getFunds()));
    }

    private static void handleAddFunds() {
        System.out.printf("%nCurrent Funds: ₹%s%n", formatMoney(userService.getFunds()));

        System.out.println("Select option from:" );
        System.out.println("1. Card");
        System.out.println("2. UPI");

        Integer choice = readInt("Select your choice(1-2): ");
        if (choice == null) {
            throw new IllegalArgumentException("Invalid choice");
        }

        PaymentProvider paymentProvider;
        switch (choice) {
            case 1 -> paymentProvider = new CardPayment();
            case 2 -> paymentProvider = new UPIPayment();
            default -> throw new IllegalArgumentException("Invalid choice");
        }

        BigDecimal amount = readBigDecimal("Enter amount to add (₹): ");
        if (amount == null) {
            return;
        }

        userService.addFunds(amount, paymentProvider);
        System.out.printf("✓ ₹%s added successfully! New balance: ₹%s%n",
                formatMoney(amount), formatMoney(userService.getFunds()));
    }

    private static void handleViewTransactions() {
        List<Transaction> transactions = userService.getTransactions();
        System.out.println("\n--- Add Funds Transaction History ---");
        if (transactions.isEmpty()) {
            System.out.println("No add-funds transactions yet.");
            return;
        }

        System.out.printf("%-36s | %-8s | %12s | %-19s%n",
                "TRANSACTION ID", "METHOD", "AMOUNT (₹)", "DATE");
        System.out.println("-".repeat(86));
        for (Transaction tx : transactions) {
            String method = tx.paymentProvider() instanceof CardPayment ? "CARD"
                    : tx.paymentProvider() instanceof UPIPayment ? "UPI"
                    : tx.paymentProvider().getClass().getSimpleName();
            System.out.printf("%-36s | %-8s | %12s | %-19s%n",
                    tx.transactionId(),
                    method,
                    formatMoney(tx.amount()),
                    tx.transactionTime().format(DATE_FORMATTER));
        }
    }

    private static String readNonEmpty(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("Input cannot be empty.");
            return null;
        }
        return input;
    }

    private static Integer readInt(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException ex) {
            System.out.println("Invalid input. Please enter a whole number.");
            return null;
        }
    }

    private static BigDecimal readBigDecimal(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException ex) {
            System.out.println("Invalid input. Please enter a valid amount (e.g. 5000 or 2500.50).");
            return null;
        }
    }

    private static String formatMoney(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static void main(String[] args) {
        initializeStocks();

        System.out.println("========================================");
        System.out.println("   Welcome to Stock Trading CLI App");
        System.out.println("========================================\n");

        while (true) {
            try {
                boolean loggedIn = authService.isLoggedIn();
                System.out.println("-------------- MAIN MENU ---------------");
                if (loggedIn) {
                    System.out.println("Logged in as: " + userService.getCurrentUser().getUsername());
                    System.out.println("""
                            1. Register (logout first)
                            2. Open Dashboard
                            3. Logout
                            4. Clear screen
                            5. Quit
                            """);
                } else {
                    System.out.println("""
                            1. Register
                            2. Login
                            3. Logout
                            4. Clear screen
                            5. Quit
                            """);
                }

                Integer choice = readInt("Enter your choice (1-5): ");
                if (choice == null) {
                    System.out.println();
                    continue;
                }

                switch (choice) {
                    case 1 -> {
                        if (loggedIn) {
                            throw new IllegalCallerException("User is already logged in. Please logout first.");
                        }
                        String username = readNonEmpty("Enter username: ");
                        if (username == null) break;
                        String password = readNonEmpty("Enter password: ");
                        if (password == null) break;
                        String output = authService.register(username, password);
                        System.out.println("✓ " + output);
                    }
                    case 2 -> {
                        if (loggedIn) {
                            System.out.println();
                            loggedInUserFunction();
                        } else {
                            String username = readNonEmpty("Enter username: ");
                            if (username == null) break;
                            String password = readNonEmpty("Enter password: ");
                            if (password == null) break;
                            String output = authService.login(username, password);
                            System.out.println("✓ " + output + " Welcome, " + username + "!\n");
                            loggedInUserFunction();
                        }
                    }
                    case 3 -> {
                        String output = authService.logout();
                        System.out.println("✓ " + output);
                    }
                    case 4 -> {
                        LiveStockSelector.clearScreen();
                        continue;
                    }
                    case 5 -> {
                        System.out.println("Saving data and exiting. Goodbye!");
                        if (stockPriceManager != null) {
                            stockPriceManager.stop();
                        }
                        userRepository.persist();
                        orderService.persist();
                        transactionService.persist();
                        scanner.close();
                        System.exit(0);
                    }
                    default -> System.out.println("Invalid choice. Please enter a number between 1 and 5.");
                }
            } catch (Exception ex) {
                GlobalExceptionHandler.handleException(ex);
            }

            System.out.println();
        }
    }
}
