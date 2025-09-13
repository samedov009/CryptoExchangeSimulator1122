package service;

import model.Coin;
import enums.CoinType;
import java.util.Map;
import java.util.Random;

public class MarketSimulator extends Thread {
    private final Map<CoinType, Coin> coins;
    private final Random random = new Random();
    private final MarketIndicatorService indicatorService;

    public MarketSimulator(Map<CoinType, Coin> coins, MarketIndicatorService indicatorService) {
        this.coins = coins;
        this.indicatorService = indicatorService;
    }

    @Override
    public void run() {
        while (true) {
            for (CoinType type : coins.keySet()) {
                Coin coin = coins.get(type);
                double change = (random.nextDouble() - 0.5) * 2; // -1% to +1%
                coin.setPrice(coin.getPrice() * (1 + change / 100));
            }
            // Record the new prices for the indicator service
            indicatorService.recordPrices(coins);
            
            try {
                Thread.sleep(5000);
            } catch (Exception e) {}
        }
    }
}
