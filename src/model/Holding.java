package model;

public class Holding {
    private double amount;
    private double totalCost;

    public Holding(double amount, double totalCost) {
        this.amount = amount;
        this.totalCost = totalCost;
    }

    public double getAmount() {
        return amount;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public double getAverageCost() {
        if (amount == 0) {
            return 0;
        }
        return totalCost / amount;
    }

    public void add(double amount, double price) {
        this.totalCost += amount * price;
        this.amount += amount;
    }

    public void remove(double amount) {
        // Average cost doesn't change when selling, so only amount is reduced.
        // The cost basis is reduced proportionally.
        if (this.amount > 0) {
            this.totalCost -= amount * getAverageCost();
            this.amount -= amount;
        }
    }

    @Override
    public String toString() {
        return String.format("%.4f units @ avg $%.2f", getAmount(), getAverageCost());
    }
}
