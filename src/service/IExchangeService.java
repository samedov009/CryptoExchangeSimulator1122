package service;

import enums.CoinType;
import model.User;

public interface IExchangeService {
    boolean buy(User user, CoinType type, double amount);
    boolean sell(User user, CoinType type, double amount);
    boolean sell(User user, CoinType type, double amount, boolean isAutoTrade);
}
