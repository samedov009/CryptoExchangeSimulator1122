package model;

import enums.CoinType;

public class Coin {
    private final CoinType type;
    private double price;

    public Coin(CoinType type, double price) {
        this.type = type;
        this.price = price;
    }

    public CoinType getType() {
        return type;
    }

    public synchronized double getPrice() {
        return price;
    }

    public synchronized void setPrice(double price) {
        if(price < 0) price = 0;
        // Increase precision to 4 decimal places for more realistic price movements on low-value assets
        this.price = Math.round(price * 10000.0) / 10000.0;
    }
}
