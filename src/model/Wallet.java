package model;

import enums.CoinType;

import java.util.HashMap;
import java.util.Map;

public class Wallet {

    private double balance;
    private final Map<CoinType, Holding> holdings = new HashMap<>();

    public Wallet(double initialBalance) {
        this.balance = initialBalance;
    }

    public synchronized double getBalance() {
        return balance;
    }

    public synchronized void deposit(double amount) {
        if (amount > 0) balance += amount;
    }

    public synchronized boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public synchronized void addCoin(CoinType type, double amount, double price) {
        holdings.computeIfAbsent(type, k -> new Holding(0, 0)).add(amount, price);
    }

    public synchronized boolean removeCoin(CoinType type, double amount) {
        if (!holdings.containsKey(type) || amount <= 0) {
            return false;
        }
        Holding holding = holdings.get(type);
        if (holding.getAmount() >= amount) {
            holding.remove(amount);
            return true;
        }
        return false;
    }

    public synchronized Map<CoinType, Holding> getHoldings() {
        return holdings;
    }

    public synchronized double getCoinAmount(CoinType type) {
        return holdings.getOrDefault(type, new Holding(0, 0)).getAmount();
    }

    public synchronized Holding getHolding(CoinType type) {
        return holdings.get(type);
    }

    public synchronized double calculatePortfolioValue(Map<CoinType, Coin> market) {
        double total = 0;
        for (Map.Entry<CoinType, Holding> entry : holdings.entrySet()) {
            CoinType type = entry.getKey();
            double amount = entry.getValue().getAmount();
            if (market.containsKey(type)) {
                double currentPrice = market.get(type).getPrice();
                total += currentPrice * amount;
            }
        }
        return total;
    }
}
