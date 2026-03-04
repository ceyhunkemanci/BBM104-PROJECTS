import java.util.HashMap;

// Represents a Chimpanzee in the zoo, subclass of Animals
public class Chimpanzee extends Animals {
    // These fields are unused due to inheritance from Animals
    private String name;
    private int age;

    // Amount of food required per meal, based on age
    private final double fedAmount;

    // Text describing the cleaning process for the chimpanzee's area
    private final String cleanText = "Sweeping the enclosure and replacing branches.";

    // Initializes a Chimpanzee with name and age, calculates feeding amount
    Chimpanzee(String name, int age) {
        super(name, age);
        this.fedAmount = 3 + (0.0125 * (age - 10));
    }

    // Feeds the chimpanzee with both meat and plant from the food stock
    @Override
    public String feedAnimal(int numOfMeal, HashMap<String, Foods> foodMap) {
        double meatOldAmount = foodMap.get("Meat").getAmount();
        double total = this.getFedAmount() * numOfMeal;
        double meatNewAmount = (meatOldAmount - total);

        if (meatNewAmount < 0) {
            return "Error: Not enough Meat\n";
        }
        foodMap.get("Meat").setAmount(meatNewAmount);

        double plantOldAmount = foodMap.get("Plant").getAmount();
        double plantNewAmount = (plantOldAmount - total);
        if (plantNewAmount < 0) {
            return "Error: Not enough Plant\n";
        }
        foodMap.get("Plant").setAmount(plantNewAmount);

        return String.format("%s has been given %.3f kgs of meat and %.3f kgs of leaves\n", this.getName(), total, total);
    }

    // Returns how much this chimpanzee eats per meal
    public double getFedAmount() {
        return fedAmount;
    }

    // Returns the clean-up procedure description
    @Override
    public String getCleanText() {
        return cleanText;
    }
}
