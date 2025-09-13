package model;

public class User {
    private final String username;
    private final String passwordHash;
    private final Wallet wallet;
    private String cardNumber;
    private boolean hasIndicatorAccess = false;
    private boolean hasAutoTraderAccess = false;
    private Double stopLossPercentage = null;

    public User(String username, String passwordHash, double initialBalance) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.wallet = new Wallet(initialBalance);
        this.cardNumber = null;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public boolean hasIndicatorAccess() {
        return hasIndicatorAccess;
    }

    public void setIndicatorAccess(boolean hasIndicatorAccess) {
        this.hasIndicatorAccess = hasIndicatorAccess;
    }

    public boolean hasAutoTraderAccess() {
        return hasAutoTraderAccess;
    }

    public void setAutoTraderAccess(boolean hasAutoTraderAccess) {
        this.hasAutoTraderAccess = hasAutoTraderAccess;
    }

    public Double getStopLossPercentage() {
        return stopLossPercentage;
    }

    public void setStopLossPercentage(Double stopLossPercentage) {
        this.stopLossPercentage = stopLossPercentage;
    }
}
