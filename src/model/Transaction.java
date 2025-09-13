package model;

import enums.CoinType;
import enums.TransactionType;

import java.time.LocalDateTime;

public class Transaction {
    private final String username;
    private final TransactionType type;
    private final CoinType coinType;
    private final double amount;
    private final double priceAtTx;
    private final LocalDateTime timestamp;
    private final String cardNumber;
    private Double realizedPl;

    // Constructor for BUY transactions
    public Transaction(String username, TransactionType type, CoinType coinType, double amount, double priceAtTx) {
        this.username = username;
        this.type = type;
        this.coinType = coinType;
        this.amount = amount;
        this.priceAtTx = priceAtTx;
        this.timestamp = LocalDateTime.now();
        this.cardNumber = null;
        this.realizedPl = null;
    }

    // Constructor for SELL transactions
    public Transaction(String username, TransactionType type, CoinType coinType, double amount, double priceAtTx, double realizedPl) {
        this.username = username;
        this.type = type;
        this.coinType = coinType;
        this.amount = amount;
        this.priceAtTx = priceAtTx;
        this.timestamp = LocalDateTime.now();
        this.cardNumber = null;
        this.realizedPl = realizedPl;
    }

    // Constructor for DEPOSIT/WITHDRAW
    public Transaction(String username, TransactionType type, double amount, String cardNumber) {
        this.username = username;
        this.type = type;
        this.coinType = null;
        this.amount = amount;
        this.priceAtTx = 0;
        this.timestamp = LocalDateTime.now();
        this.cardNumber = cardNumber;
        this.realizedPl = null;
    }

    public String getUsername() {
        return username;
    }

    public TransactionType getType() {
        return type;
    }

    public CoinType getCoinType() {
        return coinType;
    }

    public double getAmount() {
        return amount;
    }

    public double getPriceAtTx() {
        return priceAtTx;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Double getRealizedPl() {
        return realizedPl;
    }

    @Override
    public String toString() {
        if (coinType != null) {
            String tradeInfo = timestamp + " - " + type + " " + String.format("%.4f", amount) + " " + coinType + " at $" + String.format("%.2f", priceAtTx);
            if (type == TransactionType.SELL && realizedPl != null) {
                String plSign = realizedPl >= 0 ? "+" : "";
                tradeInfo += String.format(" (P/L: $%s%.2f)", plSign, realizedPl);
            }
            return tradeInfo;
        } else {
            return timestamp + " - " + type + " $" + amount + " Card: " + (cardNumber == null ? "N/A" : cardNumber);
        }
    }
}
