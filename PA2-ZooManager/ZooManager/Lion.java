import java.util.HashMap;

// Represents a Lion in the zoo, subclass of Animals
public class Lion extends Animals {
    // Amount of meat required per meal, depends on lion's age
    private final double fedAmount;

    // Text shown when cleaning lion's area
    private final String cleanText = "Removing bones and refreshing sand.";

    // Initializes a Lion with its name, age and calculates feeding amount
    Lion(String name, int age) {
        super(name, age);
        this.fedAmount = 5 + ((age - 5) * 0.050);
    }

    // Feeds the lion with meat from the food stock
    @Override
    public String feedAnimal(int numOfMeal, HashMap<String, Foods> foodMap) {
        double oldAmount = foodMap.get("Meat").getAmount();
        double newAmount = oldAmount - (fedAmount * numOfMeal);
        if (newAmount < 0) {
            return "Error: Not enough Meat\n";
        }
        foodMap.get("Meat").setAmount(newAmount);
        return String.format("%s has been given %.3f kgs of meat\n", this.getName(), (fedAmount * numOfMeal));
    }

    // Returns how much this lion eats per meal
    public double getFedAmount() {
        return fedAmount;
    }

    // Returns the clean-up procedure description
    @Override
    public String getCleanText() {
        return cleanText;
    }
}
