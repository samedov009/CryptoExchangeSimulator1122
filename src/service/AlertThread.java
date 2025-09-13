package service;

import model.Coin;
import enums.CoinType;
import java.util.Map;

public class AlertThread extends Thread {
    private final Map<CoinType,Coin> coins;

    public AlertThread(Map<CoinType,Coin> coins) { this.coins = coins; }

    @Override
    public void run() {
        Map<CoinType, Double> previous = new java.util.HashMap<>();
        for(CoinType type : coins.keySet()) previous.put(type, coins.get(type).getPrice());

        while(true) {
            for(CoinType type : coins.keySet()) {
                double current = coins.get(type).getPrice();
                double changePercent = (current - previous.get(type))/previous.get(type)*100;
                if(changePercent >= 1.5) System.out.println("ALERT: " + type + " rising +" + String.format("%.2f",changePercent) + "%");
                else if(changePercent <= -1.5) System.out.println("ALERT: " + type + " falling " + String.format("%.2f",changePercent) + "%");
                previous.put(type,current);
            }
            try { Thread.sleep(5000); } catch(Exception e) {}
        }
    }
}
