import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;


public class ZooManager {

    // Used to accumulate output text to be written later
    private StringBuilder outputBuilder = new StringBuilder();

    // Maps animal names to their respective Animal objects
    private HashMap<String, Animals> animalsMap = new HashMap<>();

    // Maps person IDs to their respective People objects
    private HashMap<Integer, People> peopleMap = new HashMap<>();

    // Maps food types to their respective Foods objects
    private HashMap<String, Foods> foodsMap = new HashMap<>();

    // Loads animal, person, and food data from input files
    public void ZooLoader(String animalInput,String personsInput,String foodsInput) {

        // Reads animal data and initializes animal objects
        try (BufferedReader br = new BufferedReader(new FileReader(animalInput))) {
            String line;
            outputBuilder.append("***********************************\n");
            outputBuilder.append("***Initializing Animal information***\n");
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length != 3) continue;
                String type = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                Animals animal = null;
                // Creates specific animal object based on type
                switch (type) {
                    case "Lion":
                        animal = new Lion(name, age);
                        outputBuilder.append(String.format("Added new Lion with name %s aged %d.\n", name, age));
                        break;
                    case "Elephant":
                        animal = new Elephant(name, age);
                        outputBuilder.append(String.format("Added new Elephant with name %s aged %d.\n", name, age));
                        break;
                    case "Chimpanzee":
                        animal = new Chimpanzee(name, age);
                        outputBuilder.append(String.format("Added new Chimpanzee with name %s aged %d.\n", name, age));
                        break;
                    case "Penguin":
                        animal = new Penguin(name, age);
                        outputBuilder.append(String.format("Added new Penguin with name %s aged %d.\n", name, age));
                        break;
                    default:
                        break;
                }
                // Stores animal object in map
                animalsMap.put(name, animal);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        // Reads person data and initializes Visitor or Personnel objects
        try (BufferedReader br = new BufferedReader(new FileReader(personsInput))) {
            String line;
            outputBuilder.append("***********************************\n");
            outputBuilder.append("***Initializing Visitor and Personnel information***\n");
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length != 3) continue;

                String type = parts[0].trim();
                String name = parts[1].trim();
                int id = Integer.parseInt(parts[2].trim());
                People person = null;
                // Creates Visitor or Personnel object based on type
                switch (type) {
                    case "Personnel":
                        person = new Personnel(name, id);
                        outputBuilder.append(String.format("Added new Personnel with id %d and name %s.\n", id, name));
                        break;
                    case "Visitor":
                        person = new Visitor(name, id);
                        outputBuilder.append(String.format("Added new Visitor with id %d and name %s.\n", id, name));
                        break;
                    default:
                        break;
                }
                // Stores person object in map
                peopleMap.put(id, person);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        // Reads food stock data and initializes food objects
        try (BufferedReader br = new BufferedReader(new FileReader(foodsInput))) {
            String line;
            outputBuilder.append("***********************************\n");
            outputBuilder.append("***Initializing Food Stock***\n");
            while ((line = br.readLine()) != null) {

                String[] parts = line.split(",");
                if (parts.length != 2) continue;
                String type = parts[0].trim();
                double amount = Double.parseDouble(parts[1].trim());
                Foods food = new Foods(type, amount);
                outputBuilder.append(String.format("There are %.3f kg of %s in stock\n", amount, type));
                // Stores food object in map
                foodsMap.put(type, food);
            }
        }
        catch (
                IOException e) {
            e.printStackTrace();
        }
    }

    // Reads and processes commands such as feeding or visiting animals
    public void commandApplier(String commandsInput){
        try (BufferedReader br = new BufferedReader(new FileReader(commandsInput))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                String opType = parts[0].trim();
                outputBuilder.append("***********************************\n");
                outputBuilder.append("***Processing new Command***\n");
                try{
                    // Lists current food stock
                    if (opType.equals("List Food Stock")) {
                        outputBuilder.append("Listing available Food Stock:\n");
                        for (Foods food : foodsMap.values()) {
                            outputBuilder.append(String.format("%s: %.3f kgs\n", food.getType(), food.getAmount()));
                        }
                        continue;
                    }

                    int id = Integer.parseInt(parts[1].trim());
                    if (!peopleMap.containsKey(id)) {
                        outputBuilder.append(String.format("Error: There are no visitors or personnel with the id %d\n", id));
                        continue;
                    }
                    String animalName = parts[2].trim();

                    // Handles the "Feed Animal" command
                    if (opType.equals("Feed Animal")) {
                        int numOfMeal = Integer.parseInt(parts[3].trim());
                        outputBuilder.append(String.format("%s attempts to feed %s.\n", peopleMap.get(id).getName(), animalName));
                        if (peopleMap.get(id) instanceof Visitor) {
                            outputBuilder.append("Error: Visitors do not have the authority to feed animals.\n");
                        } else {
                            outputBuilder.append(animalsMap.get(animalName).feedAnimal(numOfMeal, foodsMap));
                        }
                    }
                    // Handles the "Animal Visitation" command
                    else if (opType.equals("Animal Visitation")) {
                        outputBuilder.append(peopleMap.get(id).visitAnimal(animalsMap.get(animalName), animalName));
                    }
                }
                catch (NumberFormatException e) {
                    outputBuilder.append(String.format("Error processing command: %s\n", line));
                    outputBuilder.append(String.format("Error:For input string: \"%s\"\n", parts[3]));
                }
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Writes the collected output text to a file
    public void writeOutputToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            String output = outputBuilder.toString().replaceAll("\\s+$", "");
            writer.print(output);
        } catch (IOException e) {
            System.out.println("Error writing to output file: " + e.getMessage());
        }
    }
}
