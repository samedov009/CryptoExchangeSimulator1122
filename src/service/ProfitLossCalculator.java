package service;

import model.User;
import model.Transaction;
import enums.CoinType;
import model.Coin;
import model.Holding;

import java.util.List;
import java.util.Map;

public class ProfitLossCalculator {

    // Realized P/L: Sum of P/L from all sell transactions.
    public double calculateRealized(User user, List<Transaction> transactions) {
        double totalRealizedPl = 0;
        for (Transaction tx : transactions) {
            if (tx.getUsername().equals(user.getUsername()) && tx.getRealizedPl() != null) {
                totalRealizedPl += tx.getRealizedPl();
            }
        }
        return Math.round(totalRealizedPl * 100.0) / 100.0;
    }

    // Unrealized P/L: Current value of holdings minus their total cost basis.
    public double calculateUnrealized(User user, Map<CoinType, Coin> market) {
        double totalCurrentValue = 0;
        double totalCostBasis = 0;

        for (Map.Entry<CoinType, Holding> entry : user.getWallet().getHoldings().entrySet()) {
            CoinType type = entry.getKey();
            Holding holding = entry.getValue();
            double amount = holding.getAmount();

            if (amount > 0 && market.containsKey(type)) {
                double currentPrice = market.get(type).getPrice();
                totalCurrentValue += amount * currentPrice;
                totalCostBasis += holding.getTotalCost();
            }
        }
        double unrealizedPl = totalCurrentValue - totalCostBasis;
        return Math.round(unrealizedPl * 100.0) / 100.0;
    }
}
