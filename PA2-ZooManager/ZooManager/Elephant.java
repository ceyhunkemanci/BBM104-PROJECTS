import java.util.HashMap;

// Represents an Elephant in the zoo, subclass of Animals
public class Elephant extends Animals {
    // These fields are actually unused due to inheritance, can be removed
    private String name;
    private int age;

    // Amount of plant-based food required per meal
    private final double fedAmount;

    // Text describing the cleaning process for the elephant's area
    private final String cleanText = "Washing the water area.";

    // Initializes an Elephant with name and age, calculates feeding amount
    Elephant(String name, int age) {
        super(name, age);
        this.fedAmount = 10 + ((age - 20) * 0.015);
    }

    // Feeds the elephant with plant-based food from the food stock
    @Override
    public String feedAnimal(int numOfMeal, HashMap<String, Foods> foodMap) {
        double oldAmount = foodMap.get("Plant").getAmount();
        double newAmount = oldAmount - (fedAmount * numOfMeal);
        if (newAmount < 0) {
            return "Error: Not enough Plant\n";
        }
        foodMap.get("Plant").setAmount(newAmount);
        return String.format("%s has been given %.3f kgs assorted fruits and hay\n", this.getName(), (fedAmount * numOfMeal));
    }

    // Returns how much this elephant eats per meal
    public double getFedAmount() {
        return fedAmount;
    }

    // Returns the clean-up procedure description
    @Override
    public String getCleanText() {
        return cleanText;
    }
}
