import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.*;

/**
 * Manages the library system operations such as borrowing, returning items,
 * displaying users/items, and handling penalties.
 */
public class LibraryManagement {
    private static final StringBuilder outputBuilder = new StringBuilder();

    /**
     * Applies commands from the input command file and writes the result to the output file.
     *
     * @param commandsFile path to commands.txt
     * @param outputFile path to output.txt
     * @param itemsFile path to items.txt
     * @param usersFile path to users.txt
     */
    protected static void commandApplier(String commandsFile, String outputFile, String itemsFile, String usersFile) {
        Map<String, Items> itemList = LibraryManagement.loadItems(itemsFile);
        Map<String, Users> userList = LibraryManagement.loadUsers(usersFile);

        ArrayList<String[]> commandList = readTxt(commandsFile);

        for (String[] commandline : commandList) {
            switch (commandline[0]) {
                case "borrow":
                    borrowItem(commandline[1], commandline[2], commandline[3], (HashMap<String, Items>) itemList, (HashMap<String, Users>) userList);
                    autoReturn(commandline[1], commandline[2], (HashMap<String, Items>) itemList, (HashMap<String, Users>) userList);
                    break;
                case "return":
                    returnItem(commandline[1], commandline[2], (HashMap<String, Items>) itemList, (HashMap<String, Users>) userList);
                    break;
                case "pay":
                    pay(commandline[1], (HashMap<String, Users>) userList);
                    break;
                case "displayUsers":
                    outputBuilder.append("\n");
                    outputBuilder.append("\n");
                    displayUsers((HashMap<String, Users>) userList);
                    break;
                case "displayItems":
                    outputBuilder.append("\n");
                    displayItems((HashMap<String, Items>) itemList);
                    break;
            }
        }
        writeOutputToFile(outputFile);
    }

    /**
     * Allows a user to borrow an item if rules are satisfied.
     *
     * @param userId user ID
     * @param itemId item ID
     * @param borrowDate date of borrowing
     * @param itemList list of all items
     * @param userList list of all users
     */
    private static void borrowItem(String userId, String itemId, String borrowDate, HashMap<String, Items> itemList, HashMap<String, Users> userList) {
        Items item = itemList.get(itemId);
        Users user = userList.get(userId);

        if (!(Arrays.asList(user.getAllowedTypes()).contains(item.getType()))) {
            outputBuilder.append(String.format("%s cannot borrow %s item!\n", user.getName(), item.getType()));
        } else if (user.getItemsLeft() == 0) {
            outputBuilder.append(String.format("%s cannot borrow %s, since the borrow limit has been reached!\n", user.getName(), item.getName()));
        } else if (user.getPenalty() >= 6) {
            outputBuilder.append(String.format("%s cannot borrow %s, you must first pay the penalty amount! 6$\n", user.getName(), item.getName()));
        } else if (!item.isAvailable()) {
            outputBuilder.append(String.format("%s cannot borrow %s, it is not available!\n", user.getName(), item.getName()));
        } else {
            item.setAvailable(false);
            user.addBorrowedItem(itemId);
            item.setBorrowedBy(user);
            user.setItemsLeft(user.getItemsLeft() - 1);
            item.setBorrowDate(borrowDate);
            outputBuilder.append(String.format("%s successfully borrowed! %s\n", user.getName(), item.getName()));
        }
    }

    /**
     * Returns an item back to the library.
     *
     * @param userId user ID
     * @param itemId item ID
     * @param itemList list of all items
     * @param userList list of all users
     */
    private static void returnItem(String userId, String itemId, HashMap<String, Items> itemList, HashMap<String, Users> userList) {
        Items item = itemList.get(itemId);
        Users user = userList.get(userId);

        item.setAvailable(true);
        user.removeBorrowedItem(itemId);
        item.setBorrowedBy(null);
        user.setItemsLeft(user.getItemsLeft() + 1);
        item.setBorrowDate(null);

        outputBuilder.append(String.format("%s successfully returned %s\n", user.getName(), item.getName()));
    }

    /**
     * Sets the user's penalty to 0.
     *
     * @param userId user ID
     * @param userList list of all users
     */
    private static void pay(String userId, HashMap<String, Users> userList) {
        Users user = userList.get(userId);
        user.setPenalty(0);
        outputBuilder.append(String.format("%s has paid penalty\n", user.getName()));
    }

    /**
     * Shows all users and their information.
     *
     * @param userList list of all users
     */
    private static void displayUsers(HashMap<String, Users> userList) {
        Map<String, Users> sortedUserList = new TreeMap<>(userList);
        for (String userId : sortedUserList.keySet()) {
            Users user = userList.get(userId);
            outputBuilder.append(String.format("------ User Information for %s ------\n", userId));

            if (user instanceof Student) {
                Student student = (Student) user;
                outputBuilder.append(String.format("Name: %s Phone: %s\n", student.getName(), student.getPhoneNumber()));
                outputBuilder.append(String.format("Faculty: %s Department: %s Grade: %sth\n",
                        student.getFaculty(), student.getDepartment(), student.getGrade()));
            } else if (user instanceof Academic) {
                Academic academic = (Academic) user;
                outputBuilder.append(String.format("Name: %s %s Phone: %s\n",
                        academic.getTitle(), academic.getName(), academic.getPhoneNumber()));
                outputBuilder.append(String.format("Faculty: %s Department: %s\n",
                        academic.getFaculty(), academic.getDepartment()));
            } else if (user instanceof Guest) {
                Guest guest = (Guest) user;
                outputBuilder.append(String.format("Name: %s Phone: %s\n", guest.getName(), guest.getPhoneNumber()));
                outputBuilder.append(String.format("Occupation: %s\n", guest.getOccupation()));
            }

            outputBuilder.append("\n");
        }
    }

    /**
     * Shows all items and their information.
     *
     * @param itemList list of all items
     */
    private static void displayItems(HashMap<String, Items> itemList) {
        Map<String, Items> sortedItemList = new TreeMap<>(itemList);
        for (String itemId : sortedItemList.keySet()) {
            Items item = itemList.get(itemId);
            String status = item.isAvailable()
                    ? "Available"
                    : String.format("Borrowed Borrowed Date: %s Borrowed by: %s",
                    item.getBorrowDate(), item.getBorrowedBy().getName());

            outputBuilder.append(String.format("------ Item Information for %s ------\n", itemId));
            outputBuilder.append(String.format("ID: %s Name: %s Status: %s\n", itemId, item.getName(), status));

            if (item instanceof Book) {
                Book book = (Book) item;
                outputBuilder.append(String.format("Author: %s Genre: %s\n", book.getAuthor(), book.getGenre()));
            } else if (item instanceof Magazine) {
                Magazine mag = (Magazine) item;
                outputBuilder.append(String.format("Publisher: %s Category: %s\n", mag.getPublisher(), mag.getCategory()));
            } else if (item instanceof Dvd) {
                Dvd dvd = (Dvd) item;
                outputBuilder.append(String.format("Director: %s Category: %s Runtime: %s\n",
                        dvd.getDirectory(), dvd.getCategory(), dvd.getRuntime()));
            }

            outputBuilder.append("\n");
        }
    }

    /**
     * Automatically returns items if they are overdue and applies penalty.
     *
     * @param userId user ID
     * @param itemId item ID
     * @param itemList list of all items
     * @param userList list of all users
     */
    private static void autoReturn(String userId, String itemId, HashMap<String, Items> itemList, HashMap<String, Users> userList) {
        Items item = itemList.get(itemId);
        Users user = userList.get(userId);

        if (item.getBorrowDate() == null) {
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate today = LocalDate.now();
        LocalDate borrowDate = LocalDate.parse(item.getBorrowDate(), formatter);

        if (ChronoUnit.DAYS.between(borrowDate, today) >= user.getOverdue()) {
            user.setPenalty(user.getPenalty() + 2);
            user.removeBorrowedItem(itemId);
            user.setItemsLeft(user.getItemsLeft() + 1);
            item.setBorrowDate(null);
            item.setAvailable(true);
            item.setBorrowedBy(null);
        }
    }

    /**
     * Loads item data from the items.txt file.
     *
     * @param itemsFile path to items.txt
     * @return map of item IDs to item objects
     */
    protected static Map<String, Items> loadItems(String itemsFile) {
        Map<String, Items> itemMap = new HashMap<>();

        for (String[] item : readTxt(itemsFile)) {
            switch (item[0]) {
                case "B":
                    itemMap.put(item[1], new Book(item[1], item[2], item[3], item[4], item[5]));
                    break;
                case "M":
                    itemMap.put(item[1], new Magazine(item[1], item[2], item[3], item[4], item[5]));
                    break;
                case "D":
                    itemMap.put(item[1], new Dvd(item[1], item[2], item[3], item[4], item[5], item[6]));
                    break;
            }
        }
        return itemMap;
    }

    /**
     * Loads user data from the users.txt file.
     *
     * @param usersFile path to users.txt
     * @return map of user IDs to user objects
     */
    protected static Map<String, Users> loadUsers(String usersFile) {
        Map<String, Users> userMap = new HashMap<>();

        for (String[] user : readTxt(usersFile)) {
            switch (user[0]) {
                case "S":
                    userMap.put(user[2], new Student(user[1], user[2], user[3], user[5], user[4], user[6]));
                    break;
                case "A":
                    userMap.put(user[2], new Academic(user[1], user[2], user[3], user[5], user[4], user[6]));
                    break;
                case "G":
                    userMap.put(user[2], new Guest(user[1], user[2], user[3], user[4]));
                    break;
            }
        }
        return userMap;
    }

    /**
     * Reads a text file and splits each line by comma.
     *
     * @param input file path
     * @return list of string arrays
     */
    public static ArrayList<String[]> readTxt(String input) {
        ArrayList<String[]> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(input))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                list.add(parts);
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println("Error reading file");
        }
        return list;
    }

    /**
     * Writes the final output to a file.
     *
     * @param filename path to output.txt
     */
    private static void writeOutputToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            String output = outputBuilder.toString().replaceAll("\\s+$", "");
            writer.print(output);
        } catch (IOException e) {
            System.out.println("Error writing to output file: " + e.getMessage());
        }
    }
}
