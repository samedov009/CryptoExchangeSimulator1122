package service;

import model.User;
import model.Wallet;

import java.util.Map;
import java.util.HashMap;

public class UserHelper {

    public static User createPredefinedUser(String username, String password, double balance, String cardNumber) throws java.security.NoSuchAlgorithmException {
        String hashedPassword = AuthService.hashPassword(password);
        User user = new User(username, hashedPassword, balance);
        user.setCardNumber(cardNumber);
        return user;
    }

    public static void addPredefinedUsers(Map<String, User> users) {
        try {
            User u1 = createPredefinedUser("samedovomer009", "omer009", 1000, "4098584494743394");
            User u2 = createPredefinedUser("humbetlisenan007", "senan2008", 1500, "4098584471118889");
            User u3 = createPredefinedUser("yasarmemmedov014", "yasar501", 2000, "5239151706899039");

            users.put(u1.getUsername(), u1);
            users.put(u2.getUsername(), u2);
            users.put(u3.getUsername(), u3);
        } catch (java.security.NoSuchAlgorithmException e) {
            System.err.println("Fatal error: Could not hash predefined user passwords.");
            e.printStackTrace();
        }
    }
}
