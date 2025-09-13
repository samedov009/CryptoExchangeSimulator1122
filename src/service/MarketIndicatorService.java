package service;

import enums.CoinType;
import model.Coin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MarketIndicatorService {
    private static final int HISTORY_LENGTH = 10; // Track last 10 prices
    private final Map<CoinType, List<Double>> priceHistories = new HashMap<>();

    public MarketIndicatorService() {
        for (CoinType type : CoinType.values()) {
            priceHistories.put(type, new ArrayList<>());
        }
    }

    public synchronized void recordPrices(Map<CoinType, Coin> coins) {
        for (CoinType type : CoinType.values()) {
            List<Double> history = priceHistories.get(type);
            history.add(coins.get(type).getPrice());
            if (history.size() > HISTORY_LENGTH) {
                history.remove(0); // Keep history at a fixed length
            }
        }
    }

    public synchronized String getPrediction(CoinType type) {
        List<Double> history = priceHistories.get(type);
        if (history.size() < HISTORY_LENGTH) {
            return "INSUFFICIENT DATA";
        }

        double currentPrice = history.get(history.size() - 1);
        double shortTermSma = calculateSma(history, 3);
        double longTermSma = calculateSma(history, 10);

        if (shortTermSma > longTermSma * 1.01 && currentPrice > shortTermSma) {
            return "STRONG BUY SIGNAL - Price is trending up.";
        } else if (shortTermSma > longTermSma && currentPrice > shortTermSma) {
            return "BUY SIGNAL - Price shows upward momentum.";
        } else if (shortTermSma < longTermSma * 0.99 && currentPrice < shortTermSma) {
            return "STRONG SELL SIGNAL - Price is trending down.";
        } else if (shortTermSma < longTermSma && currentPrice < shortTermSma) {
            return "SELL SIGNAL - Price shows downward momentum.";
        } else {
            return "NEUTRAL / HOLD - Market is uncertain.";
        }
    }

    public synchronized String getSimpleTrend(CoinType type) {
        List<Double> history = priceHistories.get(type);
        if (history.size() < 5) { // Need at least a few data points
            return "-";
        }

        double first = history.get(history.size() - 5);
        double last = history.get(history.size() - 1);

        if (last > first * 1.005) {
            return "UP ▲";
        } else if (last < first * 0.995) {
            return "DOWN ▼";
        } else {
            return "STABLE –";
        }
    }

    private double calculateSma(List<Double> history, int period) {
        if (history.size() < period) {
            return history.get(history.size() - 1);
        }
        double sum = 0;
        List<Double> sublist = history.subList(history.size() - period, history.size());
        for (double price : sublist) {
            sum += price;
        }
        return sum / period;
    }
}
