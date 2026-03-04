import java.util.HashMap;

// Abstract base class for all animal types in the zoo
public abstract class Animals {
    // Name of the animal (immutable)
    private final String name;
    // Age of the animal (immutable)
    private final int age;

    // Constructor to initialize name and age
    Animals(String name, int age){
        this.name = name;
        this.age = age;
    }

    // Abstract method for feeding logic, to be implemented by subclasses
    public abstract String feedAnimal(int numOfMeal, HashMap<String, Foods> foodMap);

    // Abstract method for getting formatted information about the animal
    public abstract String getCleanText();

    // Returns the name of the animal
    public String getName(){
        return name;
    }

    // Returns the age of the animal
    public int getAge(){
        return age;
    }
}
