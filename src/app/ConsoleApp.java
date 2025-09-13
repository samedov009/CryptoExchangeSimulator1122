package app;

import model.*;
import enums.*;
import service.*;
import service.AuthService;

import java.util.*;

public class ConsoleApp {
    public static void main(String[] args) {
        // --- Variables, Data Types, I/O Operations ---
        Scanner scanner = new Scanner(System.in);

        // --- Collections Framework: Maps, Generics ---
        Map<CoinType, Coin> coins = new HashMap<>();
        coins.put(CoinType.BITCOIN, new Coin(CoinType.BITCOIN, 50000));
        coins.put(CoinType.ETHEREUM, new Coin(CoinType.ETHEREUM, 3000));
        coins.put(CoinType.DOGE, new Coin(CoinType.DOGE, 0.25));
        coins.put(CoinType.EUR_USD, new Coin(CoinType.EUR_USD, 1.0));
        coins.put(CoinType.XAU_USD, new Coin(CoinType.XAU_USD, 1800));

        Map<String, User> users = new HashMap<>();
        UserHelper.addPredefinedUsers(users);

        // --- OOP: Interfaces, Polymorphism, Encapsulation ---
        AuthService auth = new AuthService(users);
        List<Transaction> transactions = new ArrayList<>();
        MarketIndicatorService indicatorService = new MarketIndicatorService();
        // Programming to an interface (IExchangeService) demonstrates Polymorphism
        IExchangeService exchange = new ExchangeService(coins, transactions, indicatorService, scanner);
        ProfitLossCalculator plc = new ProfitLossCalculator();

        // --- Multithreading: Process vs Thread, Lifecycle, Synchronization ---
        // Each of these services runs in its own thread, demonstrating multithreading.
        MarketSimulator market = new MarketSimulator(coins, indicatorService);
        market.setDaemon(true); // Daemon threads don't prevent the JVM from exiting
        market.start();

        AlertThread alert = new AlertThread(coins);
        alert.setDaemon(true);
        alert.start();

        // The AutoTraderService demonstrates a background thread monitoring user data.
        AutoTraderService autoTrader = new AutoTraderService(users, coins, exchange);
        autoTrader.setDaemon(true);
        autoTrader.start();

        User currentUser = null;
        System.out.println("Welcome to Crypto/Forex Simulator!");

        // --- Loops, Control Flow (if-else), Exception Handling ---
        while (currentUser == null) {
            System.out.println("1.Login 2.Register");
            String act = scanner.nextLine();
            if (act.equals("1")) {
                System.out.print("Username: ");
                String u = scanner.nextLine();
                System.out.print("Password: ");
                String p = scanner.nextLine();
                try {
                    currentUser = auth.login(u, p);
                } catch (Exception e) {
                    System.out.println("Login failed: " + e.getMessage());
                }
            } else if (act.equals("2")) {
                System.out.print("Username: ");
                String u = scanner.nextLine();
                System.out.print("Password: ");
                String p = scanner.nextLine();
                System.out.print("Initial Balance: ");
                try {
                    double b = Double.parseDouble(scanner.nextLine()); // Wrapper Classes
                    auth.register(u, p, b);
                    System.out.println("Registered! Login now.");
                } catch (NumberFormatException e) {
                    System.out.println("Invalid balance. Please enter a number.");
                } catch (Exception e) {
                    System.out.println("Registration failed: " + e.getMessage());
                }
            }
        }

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1.Profile 2.Assets(Trade) 3.Transaction History 4.Balance 5.Market Services 6.Market View 7.My Portfolio 8.Exit");
            String choice = scanner.nextLine();

            // This is required for using the variable in a lambda expression below.
            final User finalCurrentUser = currentUser;

            switch (choice) {
                case "1":
                    System.out.println("Username: " + currentUser.getUsername());
                    System.out.println("Balance: $" + currentUser.getWallet().getBalance());
                    System.out.println("Holdings: " + currentUser.getWallet().getHoldings());
                    System.out.println("Realized P/L: $" + plc.calculateRealized(currentUser, transactions));
                    System.out.println("Unrealized P/L: $" + plc.calculateUnrealized(currentUser, coins));
                    break;
                case "2":
                    int i = 1;
                    System.out.println("--- ASSETS FOR TRADE ---");
                    for (CoinType type : CoinType.values())
                        System.out.printf("%d. %-10s ($%.4f)%n", i++, type, coins.get(type).getPrice());
                    System.out.print("Choose asset (or type 'exit' to go back): ");
                    try {
                        String assetChoice = scanner.nextLine();
                        if (assetChoice.equalsIgnoreCase("exit")) break;

                        int ac = Integer.parseInt(assetChoice);
                        CoinType sel = CoinType.values()[ac - 1];

                        System.out.print("1.Buy 2.Sell 3.Back? ");
                        String bs = scanner.nextLine();
                        if (bs.equals("3")) break;

                        if (bs.equals("1") || bs.equals("2")) {
                            System.out.print("Amount: ");
                            double amt = Double.parseDouble(scanner.nextLine());
                            if (bs.equals("1")) exchange.buy(currentUser, sel, amt);
                            else exchange.sell(currentUser, sel, amt);
                        } else {
                            System.out.println("Invalid option.");
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid input. Please try again.");
                    }
                    break;
                case "3":
                    System.out.println("--- TRANSACTION HISTORY ---");
                    // Using Java Streams to filter transactions for the current user.
                    List<Transaction> userTransactions = transactions.stream()
                            .filter(tx -> tx.getUsername().equals(finalCurrentUser.getUsername()))
                            .collect(java.util.stream.Collectors.toList());

                    if (userTransactions.isEmpty()) {
                        System.out.println("No transaction history found.");
                    } else {
                        for (Transaction tx : userTransactions) {
                            System.out.println(tx);
                        }
                    }
                    break;
                case "4":
                    System.out.println("Balance: $ " + currentUser.getWallet().getBalance());
                    System.out.println("1.Deposit 2.Withdraw 3.Back");
                    String bw = scanner.nextLine();

                    if (bw.equals("1")) {
                        System.out.print("Amount to deposit: ");
                        try {
                            double amt2 = Double.parseDouble(scanner.nextLine());
                            currentUser.getWallet().deposit(amt2);
                            transactions.add(new Transaction(currentUser.getUsername(), TransactionType.DEPOSIT, amt2, "**** **** **** 1234"));
                            System.out.println("Deposit successful.");
                            System.out.printf("New balance: $%.2f%n", currentUser.getWallet().getBalance());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid amount.");
                        }
                    } else if (bw.equals("2")) {
                        String cardToUse = null;
                        if (currentUser.getCardNumber() != null) {
                            String savedCard = currentUser.getCardNumber();
                            String maskedCard = "**** **** **** " + savedCard.substring(savedCard.length() - 4);
                            System.out.printf("You have a saved card: %s%n", maskedCard);
                            System.out.print("Withdraw to this card? (1.Yes 2.Use a different card): ");
                            String cardChoice = scanner.nextLine();
                            if (cardChoice.equals("1")) {
                                cardToUse = savedCard;
                            }
                        }

                        if (cardToUse == null) {
                            while (true) { // Loop until a valid card is entered or user goes back
                                System.out.print("Enter 16-digit card number (or type 'back'): ");
                                String newCardInput = scanner.nextLine();
                                if (newCardInput.equalsIgnoreCase("back")) {
                                    cardToUse = null;
                                    break;
                                }
                                String newCard = newCardInput.replaceAll("[\\s-]+", "");
                                if (newCard.length() == 16 && newCard.matches("\\d+")) {
                                    cardToUse = newCard;
                                    break;
                                } else {
                                    System.out.println("Invalid card number. Please try again.");
                                }
                            }
                        }

                        if (cardToUse != null) {
                            if (currentUser.getCardNumber() == null || !currentUser.getCardNumber().equals(cardToUse)) {
                                System.out.print("Save this card for future withdrawals? (1.Yes 2.No): ");
                                if (scanner.nextLine().equals("1")) {
                                    currentUser.setCardNumber(cardToUse);
                                    System.out.println("Card number saved.");
                                }
                            }

                            System.out.print("Amount to withdraw: ");
                            try {
                                double amount = Double.parseDouble(scanner.nextLine());
                                if (currentUser.getWallet().withdraw(amount)) {
                                    transactions.add(new Transaction(currentUser.getUsername(), TransactionType.WITHDRAW, amount, cardToUse));
                                    System.out.println("Withdrawal successful.");
                                    System.out.printf("New balance: $%.2f%n", currentUser.getWallet().getBalance());
                                } else {
                                    System.out.println("Insufficient balance.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid amount.");
                            }
                        }
                    } else if (!bw.equals("3")) {
                        System.out.println("Invalid choice.");
                    }
                    break;
                case "5": // Market Services Sub-Menu
                    handleMarketServices(currentUser, scanner);
                    break;
                case "6": // Market View
                    showMarketView(coins, indicatorService, scanner);
                    break;
                case "7": // My Portfolio
                    handlePortfolio(currentUser, coins, exchange, scanner);
                    break;
                case "8":
                    System.out.println("Exiting...");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void handlePortfolio(User currentUser, Map<CoinType, Coin> market, IExchangeService exchange, Scanner scanner) {
        System.out.println("\n--- MY PORTFOLIO ---");
        Map<CoinType, Holding> holdings = currentUser.getWallet().getHoldings();
        if (holdings.isEmpty() || holdings.values().stream().allMatch(h -> h.getAmount() < 0.0001)) {
            System.out.println("You have no open positions.");
            return;
        }

        // Create a stable, numbered list of positions for selection
        List<Map.Entry<CoinType, Holding>> openPositions = new ArrayList<>();
        for (Map.Entry<CoinType, Holding> entry : holdings.entrySet()) {
            if (entry.getValue().getAmount() > 0.0001) { // Only show positions with a meaningful amount
                openPositions.add(entry);
            }
        }

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("%-4s | %-10s | %-20s | %-20s | %-15s%n", "NO", "ASSET", "AMOUNT", "AVG. COST", "UNREALIZED P/L");
        System.out.println("--------------------------------------------------------------------------------");

        for (int i = 0; i < openPositions.size(); i++) {
            Map.Entry<CoinType, Holding> position = openPositions.get(i);
            CoinType type = position.getKey();
            Holding holding = position.getValue();
            double currentPrice = market.get(type).getPrice();
            double pnl = (currentPrice - holding.getAverageCost()) * holding.getAmount();
            String pnlColor = pnl >= 0 ? "+" : ""; // Simple color placeholder

            System.out.printf("%-4d | %-10s | %-20.4f | $%-19.2f | $%s%-14.2f%n",
                    (i + 1), type, holding.getAmount(), holding.getAverageCost(), pnlColor, pnl);
        }
        System.out.println("--------------------------------------------------------------------------------");

        try {
            System.out.print("Select a position to close (sell), or type 'exit' to return: ");
            String input = scanner.nextLine();
            if (input.equalsIgnoreCase("exit")) return;

            int choice = Integer.parseInt(input) - 1;
            if (choice < 0 || choice >= openPositions.size()) {
                System.out.println("Invalid selection.");
                return;
            }

            Map.Entry<CoinType, Holding> selectedPosition = openPositions.get(choice);
            CoinType typeToSell = selectedPosition.getKey();
            double maxAmount = selectedPosition.getValue().getAmount();

            System.out.printf("How much %s do you want to sell? (Max: %.4f) or type 'all': ", typeToSell, maxAmount);
            String amountInput = scanner.nextLine();
            double amountToSell;

            if (amountInput.equalsIgnoreCase("all")) {
                amountToSell = maxAmount;
            } else {
                amountToSell = Double.parseDouble(amountInput);
            }

            if (amountToSell > 0 && amountToSell <= maxAmount) {
                exchange.sell(currentUser, typeToSell, amountToSell);
            } else {
                System.out.println("Invalid amount.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
    }

    private static void showMarketView(Map<CoinType, Coin> coins, MarketIndicatorService indicatorService, Scanner scanner) {
        while (true) {
            // This simulates clearing the screen in a simple way
            for (int i = 0; i < 50; ++i) System.out.println();

            System.out.println("--- REAL-TIME MARKET VIEW ---");
            System.out.println("--------------------------------------------------");
            System.out.printf("%-15s | %-15s | %-10s%n", "ASSET", "PRICE", "TREND");
            System.out.println("--------------------------------------------------");

            for (CoinType type : CoinType.values()) {
                double price = coins.get(type).getPrice();
                String trend = indicatorService.getSimpleTrend(type);
                System.out.printf("%-15s | $%-14.4f | %-10s%n", type, price, trend);
            }

            System.out.println("--------------------------------------------------");
            System.out.println("(Press Enter to refresh, type 'exit' to return to menu)");

            String input = scanner.nextLine();
            if (input.equalsIgnoreCase("exit")) {
                break;
            }
        }
    }

    private static void handleMarketServices(User currentUser, Scanner scanner) {
        System.out.println("\n--- Market Services ---");
        System.out.println("1. Purchase Market Indicator ($100)");
        System.out.println("2. Purchase Auto-Trader (Stop-Loss) ($250)");
        if (currentUser.hasAutoTraderAccess()) {
            System.out.println("3. Set/Update Stop-Loss Percentage");
        }
        System.out.println("4. Back to Main Menu");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1":
                if (currentUser.hasIndicatorAccess()) {
                    System.out.println("Market Indicator service is already active.");
                } else if (currentUser.getWallet().withdraw(100)) {
                    currentUser.setIndicatorAccess(true);
                    System.out.println("Market Indicator purchased successfully!");
                } else {
                    System.out.println("Insufficient balance.");
                }
                break;
            case "2":
                if (currentUser.hasAutoTraderAccess()) {
                    System.out.println("Auto-Trader service is already active.");
                } else if (currentUser.getWallet().withdraw(250)) {
                    currentUser.setAutoTraderAccess(true);
                    System.out.println("Auto-Trader purchased successfully! You can now set a stop-loss percentage.");
                } else {
                    System.out.println("Insufficient balance.");
                }
                break;
            case "3":
                if (currentUser.hasAutoTraderAccess()) {
                    System.out.print("Enter stop-loss percentage (e.g., 25 for 25%): ");
                    try {
                        double percentage = Double.parseDouble(scanner.nextLine());
                        if (percentage > 0 && percentage < 100) {
                            currentUser.setStopLossPercentage(percentage);
                            System.out.println("Stop-loss set to " + percentage + "%\n");
                        } else {
                            System.out.println("Please enter a percentage between 0 and 100.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Please enter a number.");
                    }
                } else {
                     System.out.println("Invalid choice.");
                }
                break;
            case "4":
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }
}