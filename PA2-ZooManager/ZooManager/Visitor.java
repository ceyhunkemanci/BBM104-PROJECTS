// Represents a Visitor in the zoo, subclass of People
public class Visitor extends People {

    // Initializes a Visitor with name and ID
    Visitor(String name, int id) {
        super(name, id);
    }

    // Handles the visit operation for a visitor
    @Override
    public String visitAnimal(Animals animal, String animalName) {
        return String.format("%s tried  to register for a visit to %s.\n" +
                "%s successfully visited %s.\n", name, animal.getName(), name , animal.getName());
    }
}
