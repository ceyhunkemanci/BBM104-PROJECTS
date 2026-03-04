// Represents a type of food and its available amount in the zoo
public class Foods {
    // Type of food (e.g., Meat, Fish, Plant)
    private final String type;

    // Current amount of the food in kilograms
    private double amount;

    // Constructor to initialize food type and amount
    Foods(String type, double amount) {
        this.type = type;
        this.amount = amount;
    }

    // Returns the type of the food
    public String getType() {
        return type;
    }

    // Returns the current amount of the food
    public double getAmount() {
        return amount;
    }

    // Updates the amount of the food
    public void setAmount(double amount) {
        this.amount = amount;
    }
}
