import java.util.ArrayList;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

/**
 * Manages the dungeon grid and pathfinding.
 */
public class Dungeon {
    static int totalPath = 0;
    int startX, startY, endX, endY, rows, cols;
    Room[][] rooms;
    boolean[][] visited;
    Player player;
    boolean dungeonHasKey;
    ArrayList<Node> path = new ArrayList<>();
    ArrayList<Node> bestPath = new ArrayList<>();

    Dungeon(Room[][] rooms, int startX, int startY, int endX, int endY, Player player, boolean dungeonHasKey) {
        this.rooms = rooms;
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.player = player;
        this.dungeonHasKey = dungeonHasKey;
        this.rows = rooms.length;
        this.cols = rooms[0].length;
        this.visited = new boolean[rows][cols];
    }

    boolean isValid(int x, int y) {
        return (x >= 0 && x < rows && y >= 0 && y < cols && !visited[x][y]);
    }

    /**
     * Depth-first search to find the best path.
     * @param x current x coordinate
     * @param y current y coordinate
     * @param initialPlayer current player state
     */
    public void dfs(int x, int y, Player initialPlayer) {
        Player player = new Player(initialPlayer);

        if (x == endX && y == endY && player.isKeyFound()) {
            totalPath++;
            path.add(new Node(x, y, player.getHP()));
            if (bestPath.isEmpty() || path.get(path.size() - 1).health > bestPath.get(bestPath.size() - 1).health) {
                bestPath = new ArrayList<>(path);
            }
            else if (path.get(path.size() - 1).health == bestPath.get(bestPath.size() - 1).health) {
                if (path.size() < bestPath.size()) {
                    bestPath = new ArrayList<>(path);
                }
            }
            path.remove(path.size() - 1);
            return;
        }
        visited[x][y] = true;
        rooms[x][y].effect(player);
        if (player.getHP() <= 0) {
            visited[x][y] = false;
            if (!path.isEmpty()) {
            }

            return;
        }
        path.add(new Node(x, y, player.getHP()));
        int[] dx = { -1, 0, 1, 0 };
        int[] dy = { 0, 1, 0, -1 };
        for (int i = 0; i < 4; i++) {
            int newX = x + dx[i];
            int newY = y + dy[i];
            if (isValid(newX, newY)) {
                dfs(newX, newY, player);

            }
        }
        visited[x][y] = false;
        if (!path.isEmpty()) {
            path.remove(path.size() - 1);
        }

    }

    /**
     * Initiates pathfinding and writes output to file.
     * @param outputFilePath the file to write results
     */
    public void findPath(String outputFilePath) {

        dfs(startX, startY, player);
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFilePath))) {
            if (bestPath.isEmpty()) {
                writer.println("RESULT: FAILURE");
                writer.println("MAX_HEALTH: " + player.getMaxHP());
                if (!dungeonHasKey) {
                    writer.println("REASON: No key found.");
                } else {
                    writer.println("REASON: Player died before reaching the exit.");
                }
                return;
            }
            writer.println("RESULT: SUCCESS");
            writer.println("MAX_HEALTH: " + player.getMaxHP());
            writer.println("REMAINING_HEALTH: " + bestPath.get(bestPath.size() - 1).health);
            writer.println("STEPS: " + (bestPath.size() - 1));
            writer.println("PATH:");
            for (int i = 0; i < bestPath.size(); i++) {
                writer.print(bestPath.get(i).toString());
                if (i < bestPath.size() - 1) {
                    writer.print(" -> ");
                }
            }
            writer.println();
        } catch (IOException e) {
            System.out.println("An error occurred while writing to the output file.");
            e.printStackTrace();
        }
    }

    static class Node {
        int x, y, health;

        Node(int x, int y, int health) {
            this.x = x;
            this.y = y;
            this.health = health;
        }

        @Override
        public String toString() {
            return "(" + x + "," + y + "," + health + ")";
        }
    }
}
