package models;

/**
 * Class Item
 * Merepresentasikan item yang dimiliki Player di dalam inventory.
 */
public class Item {
    private String name;
    private String type; // "HEAL" atau "BUFF"
    private int power;
    private int quantity;

    public Item(String name, String type, int power, int quantity) {
        this.name = name;
        this.type = type;
        this.power = power;
        this.quantity = Math.max(0, quantity);
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public int getPower() {
        return power;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    public boolean isAvailable() {
        return this.quantity > 0;
    }

    public boolean consume() {
        if (!isAvailable()) {
            return false;
        }
        this.quantity--;
        return true;
    }

    public void addQuantity(int amount) {
        if (amount > 0) {
            this.quantity += amount;
        }
    }
}