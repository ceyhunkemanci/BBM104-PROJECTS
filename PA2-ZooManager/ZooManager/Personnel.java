// Represents a Personnel (staff) in the zoo, subclass of People
public class Personnel extends People {

    // Initializes a Personnel with name and ID
    Personnel(String name, int id) {
        super(name, id);
    }

    // Handles the cleaning operation when personnel visits an animal
    @Override
    public String visitAnimal(Animals animal, String animalName) {
        // Message indicating an attempt to clean the animal's habitat
        String returnText = String.format("%s attempts to clean %s's habitat.\n", name, animalName);

        // If the animal does not exist, return error message
        if (animal == null) {
            return returnText + String.format("Error: There are no animals with the name %s.\n", animalName);
        }

        // Return detailed cleaning message including the animal's specific cleaning text
        return returnText + String.format("%s started cleaning %s's habitat.\n" +
                "Cleaning %s's habitat: %s\n", name, animal.getName(), animal.getName(), animal.getCleanText());
    }
}
