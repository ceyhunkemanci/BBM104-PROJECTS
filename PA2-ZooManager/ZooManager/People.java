// Abstract base class representing a person in the zoo (either Visitor or Personnel)
public abstract class People {
    // Name of the person
    String name;

    // Unique ID of the person
    int id;

    // Abstract method for visiting an animal, implemented differently by Visitor and Personnel
    public abstract String visitAnimal(Animals animal, String animalName);

    // Constructor to initialize name and ID
    People(String name, int id) {
        this.name = name;
        this.id = id;
    }

    // Returns the name of the person
    public String getName() {
        return name;
    }

    // Returns the ID of the person
    public int getId() {
        return id;
    }
}
