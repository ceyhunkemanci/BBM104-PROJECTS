import java.util.HashMap;

// Represents a Penguin in the zoo, subclass of Animals
public class Penguin extends Animals {
    // These fields are unused due to inheritance from Animals
    private String name;
    private int age;

    // Amount of fish required per meal
    private final double fedAmount;

    // Text describing the cleaning process for the penguin's area
    private final String cleanText = "Replenishing ice and scrubbing walls.";

    // Initializes a Penguin with name and age, calculates feeding amount
    Penguin(String name, int age) {
        super(name, age);
        this.fedAmount = 3 + ((age - 4) * 0.040);
    }

    // Feeds the penguin with fish from the food stock
    @Override
    public String feedAnimal(int numOfMeal, HashMap<String, Foods> foodMap) {
        double oldAmount = foodMap.get("Fish").getAmount();
        double newAmount = oldAmount - (fedAmount * numOfMeal);
        if (newAmount < 0) {
            return "Error: Not enough Fish\n";
        }
        foodMap.get("Fish").setAmount(newAmount);
        return String.format("%s has been given %.3f kgs of various kinds of fish\n", this.getName(), (fedAmount * numOfMeal));
    }

    // Returns how much this penguin eats per meal
    public double getFedAmount() {
        return fedAmount;
    }

    // Returns the clean-up procedure description
    @Override
    public String getCleanText() {
        return cleanText;
    }
}
