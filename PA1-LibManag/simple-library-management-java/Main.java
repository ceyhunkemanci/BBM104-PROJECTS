/**
 * The Main class serves as the entry point for the Library Management System.
 * It checks for the correct number of command-line arguments and initiates the
 * processing of library commands.
 */
public class Main {

    /**
     * The main method verifies the command-line arguments and calls the commandApplier method.
     *
     * @param args An array of command-line arguments:
     *             <ul>
     *               <li>args[0] - Path to items.txt</li>
     *               <li>args[1] - Path to users.txt</li>
     *               <li>args[2] - Path to commands.txt</li>
     *               <li>args[3] - Path to output.txt</li>
     *             </ul>
     */
    public static void main(String[] args) {
        if (args.length != 4) {
            System.err.println("True Usage: java Main <items.txt> <users.txt> <commands.txt> <output.txt>");
            return;
        }

        String items = args[0];
        String users = args[1];
        String commands = args[2];
        String output = args[3];

        LibraryManagement.commandApplier(commands, output, items, users);
    }
}
