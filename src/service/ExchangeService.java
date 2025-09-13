package service;

import model.User;
import model.Coin;
import model.Transaction;
import enums.CoinType;
import enums.TransactionType;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ExchangeService implements IExchangeService {
    private final Map<CoinType, Coin> coins;
    private final List<Transaction> transactions;
    private final MarketIndicatorService indicatorService;
    private final Scanner scanner;

    public ExchangeService(Map<CoinType, Coin> coins, List<Transaction> transactions, MarketIndicatorService indicatorService, Scanner scanner) {
        this.coins = coins;
        this.transactions = transactions;
        this.indicatorService = indicatorService;
        this.scanner = scanner;
    }

    @Override
    public boolean buy(User user, CoinType type, double amount) {
        if (user.hasIndicatorAccess()) {
            String prediction = indicatorService.getPrediction(type);
            System.out.println("\n--- Market Indicator ---");
            System.out.println(prediction);
            System.out.println("------------------------");
            System.out.print("Do you still want to BUY? (1.Yes 2.No): ");
            String choice = scanner.nextLine();
            if (!choice.equals("1")) {
                System.out.println("Trade cancelled.");
                return false;
            }
        }

        Coin coin = coins.get(type);
        double price = coin.getPrice();
        double totalCost = price * amount;
        synchronized (user.getWallet()) {
            if (user.getWallet().getBalance() >= totalCost) {
                user.getWallet().withdraw(totalCost);
                user.getWallet().addCoin(type, amount, price);
                transactions.add(new Transaction(user.getUsername(), TransactionType.BUY, type, amount, price));
                System.out.println("Bought " + amount + " " + type + " at $" + price);
                return true;
            } else {
                System.out.println("Insufficient balance.");
                return false;
            }
        }
    }

    @Override
    public boolean sell(User user, CoinType type, double amount) {
        return sell(user, type, amount, false);
    }

    @Override
    public boolean sell(User user, CoinType type, double amount, boolean isAutoTrade) {
        if (!isAutoTrade && user.hasIndicatorAccess()) {
            String prediction = indicatorService.getPrediction(type);
            System.out.println("\n--- Market Indicator ---");
            System.out.println(prediction);
            System.out.println("------------------------");
            System.out.print("Do you still want to SELL? (1.Yes 2.No): ");
            String choice = scanner.nextLine();
            if (!choice.equals("1")) {
                System.out.println("Trade cancelled.");
                return false;
            }
        }

        Coin coin = coins.get(type);
        double price = coin.getPrice();
        synchronized (user.getWallet()) {
            double averageCost = user.getWallet().getHolding(type) != null ? user.getWallet().getHolding(type).getAverageCost() : 0;

            if (user.getWallet().removeCoin(type, amount)) {
                double totalGain = price * amount;
                user.getWallet().deposit(totalGain);

                double realizedPl = (price - averageCost) * amount;

                transactions.add(new Transaction(user.getUsername(), TransactionType.SELL, type, amount, price, realizedPl));
                
                if (isAutoTrade) {
                    System.out.printf("\n!!! AUTO-SELL TRIGGERED (STOP-LOSS) for %s !!!%n", user.getUsername());
                }
                
                String plString = realizedPl >= 0 ? "profit" : "loss";
                System.out.printf("Sold %.4f %s at $%.2f for a %s of $%.2f%n", amount, type, price, plString, Math.abs(realizedPl));
                return true;
            } else {
                if (isAutoTrade) {
                    // Don't print anything for auto-trader if it fails, to avoid spam
                }
                else {
                    System.out.println("Insufficient holdings.");
                }
                return false;
            }
        }
    }

}

