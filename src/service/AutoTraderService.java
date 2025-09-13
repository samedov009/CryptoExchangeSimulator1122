package service;

import enums.CoinType;
import model.Coin;
import model.Holding;
import model.User;

import java.util.Map;

// This class represents a background process (Thread) for automated trading.
public class AutoTraderService extends Thread {
    private final Map<String, User> users;
    private final Map<CoinType, Coin> market;
    private final IExchangeService exchangeService;

    public AutoTraderService(Map<String, User> users, Map<CoinType, Coin> market, IExchangeService exchangeService) {
        this.users = users;
        this.market = market;
        this.exchangeService = exchangeService;
    }

    @Override
    public void run() {
        // This demonstrates the thread lifecycle and control.
        while (true) {
            try {
                // Iterate over a copy of users to avoid ConcurrentModificationException if users log in/out
                for (User user : users.values()) {
                    if (user.hasAutoTraderAccess() && user.getStopLossPercentage() != null) {
                        checkAndExecuteStopLoss(user);
                    }
                }

                // The thread sleeps for a defined interval.
                Thread.sleep(5000); // Check every 5 seconds
            } catch (InterruptedException e) {
                System.err.println("AutoTraderService was interrupted.");
                // Restore the interrupted status
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                // Catching other exceptions to prevent the thread from dying
                System.err.println("An error occurred in AutoTraderService: " + e.getMessage());
            }
        }
    }

    private void checkAndExecuteStopLoss(User user) {
        // Using the Collections Framework (Map) and Generics
        for (Map.Entry<CoinType, Holding> entry : user.getWallet().getHoldings().entrySet()) {
            CoinType type = entry.getKey();
            Holding holding = entry.getValue();

            if (holding.getAmount() <= 0) {
                continue;
            }

            double currentPrice = market.get(type).getPrice();
            double totalCost = holding.getTotalCost();
            double currentValue = holding.getAmount() * currentPrice;
            
            if (totalCost == 0) continue; // Avoid division by zero if coins were acquired for free

            double unrealizedPlPercentage = ((currentValue - totalCost) / totalCost) * 100;

            // Control Flow (if-else)
            if (unrealizedPlPercentage <= -user.getStopLossPercentage()) {
                System.out.printf("DEBUG: Stop-loss triggered for %s on %s. Unrealized P/L: %.2f%%%n", 
                                user.getUsername(), type, unrealizedPlPercentage);
                
                // Execute the automated sell
                exchangeService.sell(user, type, holding.getAmount(), true);
            }
        }
    }
}
