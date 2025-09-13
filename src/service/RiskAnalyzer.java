package service;

import model.Coin;
import enums.CoinType;

import java.util.Map;

public class RiskAnalyzer {
    private final Map<CoinType, Double> previousPrices;

    public RiskAnalyzer(Map<CoinType, Coin> coins) {
        previousPrices = new java.util.HashMap<>();
        for(CoinType type : coins.keySet()) {
            previousPrices.put(type, coins.get(type).getPrice());
        }
    }

    public void analyze(Map<CoinType, Coin> coins) {
        for(CoinType type : coins.keySet()) {
            double prev = previousPrices.get(type);
            double current = coins.get(type).getPrice();
            double changePercent = ((current - prev)/prev)*100;
            if(Math.abs(changePercent) >= 2) { // 2% threshold
                System.out.println("ALERT: " + type + " changed " + String.format("%.2f", changePercent) + "% since last check!");
            }
            previousPrices.put(type, current);
        }
    }
}
