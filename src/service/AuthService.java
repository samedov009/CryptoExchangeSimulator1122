package service;

import model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

public class AuthService {
    private final Map<String,User> users;

    public AuthService(Map<String,User> users) {
        this.users = users;
    }

    public User register(String username, String password, double initialBalance) throws Exception {
        if(users.containsKey(username)) throw new Exception("Username already exists");
        String hash = hashPassword(password);
        User user = new User(username, hash, initialBalance);
        users.put(username,user);
        return user;
    }

    public User login(String username, String password) throws Exception {
        if(!users.containsKey(username)) throw new Exception("User not found");
        User user = users.get(username);
        if(user.getPasswordHash().equals(hashPassword(password))) return user;
        else throw new Exception("Invalid password");
    }

    public static String hashPassword(String password) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(password.getBytes());
        StringBuilder hexString = new StringBuilder();
        for(byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if(hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
