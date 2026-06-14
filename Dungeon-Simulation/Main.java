import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

/**
 * Main class to run the dungeon game.
 */
public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java Main <input_file> <output_file>");
            return;
        }
        String filePath = args[0]; 
        String outputFilePath = args[1];
        Dungeon dungeon = readFile(filePath);
        if (dungeon != null) {
            dungeon.findPath(outputFilePath);
        }
    }

    /**
     * Reads the file and creates a dungeon instance.
     * @param filePath the path to the input file
     * @return the created dungeon
     */
    public static Dungeon readFile(String filePath) {
        try {
            File file = new File(filePath);
            Scanner scanner = new Scanner(file);
            int rows = scanner.nextInt();
            int cols = scanner.nextInt();
            int maxHealth = scanner.nextInt();
            
            int startX = scanner.nextInt();
            int startY = scanner.nextInt();
            int endX = scanner.nextInt();
            int endY = scanner.nextInt();
            Room[][] rooms = new Room[rows][cols];
            boolean dungeonHasKey = false;
            
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (scanner.hasNext()) {
                        char roomType = scanner.next().charAt(0);
                        switch (roomType) {
                            case 'X':
                                rooms[i][j] = new ExitRoom();
                                break;
                            case 'E':
                                rooms[i][j] = new EmptyRoom();
                                break;
                            case 'H':
                                rooms[i][j] = new HealingRoom();
                                break;
                            case 'M':
                                rooms[i][j] = new MonsterRoom();
                                break;
                            case 'T':
                                rooms[i][j] = new TrapRoom();
                                break;
                            case 'K':
                                rooms[i][j] = new KeyRoom();
                                dungeonHasKey = true;
                                break;
                            case 'A':
                                rooms[i][j] = new ArtifactRoom('A');
                                break;
                            case 'L':
                                rooms[i][j] = new ArtifactRoom('L');
                                break;    
                            case 'B':
                                rooms[i][j] = new ArtifactRoom('B');
                                break; 
                            default:
                                System.out.println("Invalid room type: " + roomType);
                                return null;
                        }
                    }
                }
            }

            scanner.close();
            Player player = new Player(maxHealth);
            Dungeon dungeon = new Dungeon(rooms, startX, startY, endX, endY, player, dungeonHasKey);
            
            return dungeon;
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + filePath);
            return null;
        }
    }
}
