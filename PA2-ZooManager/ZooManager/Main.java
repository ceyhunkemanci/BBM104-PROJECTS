public class Main {
    public static void main(String[] args) {
        // Reads file paths from command-line arguments
        String animalInput = args[0];
        String personsInput = args[1];
        String foodsInput = args[2];
        String commandsInput = args[3];
        String output = args[4];

        // Creates an instance of ZooManager to handle zoo operations
        ZooManager zooManager = new ZooManager();

        // Loads initial data from the input files
        zooManager.ZooLoader(animalInput, personsInput, foodsInput);

        // Applies commands such as feeding or visiting animals
        zooManager.commandApplier(commandsInput);

        // Writes the resulting output to the specified file
        zooManager.writeOutputToFile(output);
    }
}
