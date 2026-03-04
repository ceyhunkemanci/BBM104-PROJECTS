import java.util.ArrayList;

/**
 * Represents a general user in the library system.
 */
public class Users {
    private final String name;
    private final String id;
    private final String phoneNumber;
    private int penalty;
    protected int itemsLeft;
    protected int overdue;
    private final ArrayList<String> borrowedItems = new ArrayList<>();
    protected String[] allowedTypes;

    /**
     * Constructor for a user.
     *
     * @param name user name
     * @param id user ID
     * @param phoneNumber user's phone number
     */
    public Users(String name, String id, String phoneNumber) {
        this.name = name;
        this.id = id;
        this.phoneNumber = phoneNumber;
        this.penalty = 0;
    }

    /**
     * @return user's name
     */
    public String getName() {
        return name;
    }

    /**
     * @return user's phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * @return user's current penalty amount
     */
    public int getPenalty() {
        return penalty;
    }

    /**
     * Sets the user's penalty amount.
     *
     * @param penalty penalty to set
     */
    public void setPenalty(int penalty) {
        this.penalty = penalty;
    }

    /**
     * @return how many items the user can still borrow
     */
    public int getItemsLeft() {
        return itemsLeft;
    }

    /**
     * Sets how many items the user can still borrow.
     *
     * @param itemsLeft number of items left
     */
    public void setItemsLeft(int itemsLeft) {
        this.itemsLeft = itemsLeft;
    }

    /**
     * @return maximum days before the item is overdue
     */
    public int getOverdue() {
        return overdue;
    }

    /**
     * @return list of item IDs the user has borrowed
     */
    public ArrayList<String> getBorrowedItems() {
        return borrowedItems;
    }

    /**
     * Adds an item to the borrowed list.
     *
     * @param itemId item ID
     */
    public void addBorrowedItem(String itemId) {
        this.borrowedItems.add(itemId);
    }

    /**
     * Removes an item from the borrowed list.
     *
     * @param itemId item ID
     */
    public void removeBorrowedItem(String itemId) {
        this.borrowedItems.remove(itemId);
    }

    /**
     * @return list of allowed item types the user can borrow
     */
    public String[] getAllowedTypes() {
        return allowedTypes;
    }
}

/**
 * Represents a student user.
 */
class Student extends Users {
    private final String faculty;
    private final String department;
    private final String grade;

    /**
     * Constructor for a student.
     *
     * @param name student's name
     * @param id student's ID
     * @param phoneNumber student's phone number
     * @param faculty student's faculty
     * @param department student's department
     * @param grade student's grade
     */
    public Student(String name, String id, String phoneNumber, String faculty, String department, String grade) {
        super(name, id, phoneNumber);
        this.faculty = faculty;
        this.department = department;
        this.grade = grade;
        this.itemsLeft = 5;
        this.allowedTypes = new String[]{"normal", "rare", "limited"};
        this.overdue = 30;
    }

    /**
     * @return student's faculty
     */
    public String getFaculty() {
        return faculty;
    }

    /**
     * @return student's department
     */
    public String getDepartment() {
        return department;
    }

    /**
     * @return student's grade
     */
    public String getGrade() {
        return grade;
    }
}

/**
 * Represents an academic user.
 */
class Academic extends Users {
    private final String faculty;
    private final String department;
    private final String title;

    /**
     * Constructor for an academic.
     *
     * @param name academic's name
     * @param id academic's ID
     * @param phoneNumber academic's phone number
     * @param faculty academic's faculty
     * @param department academic's department
     * @param title academic's title
     */
    public Academic(String name, String id, String phoneNumber, String faculty, String department, String title) {
        super(name, id, phoneNumber);
        this.faculty = faculty;
        this.department = department;
        this.title = title;
        this.itemsLeft = 3;
        this.allowedTypes = new String[]{"normal", "reference", "rare", "limited"};
        this.overdue = 15;
    }

    /**
     * @return academic's faculty
     */
    public String getFaculty() {
        return faculty;
    }

    /**
     * @return academic's department
     */
    public String getDepartment() {
        return department;
    }

    /**
     * @return academic's title
     */
    public String getTitle() {
        return title;
    }
}

/**
 * Represents a guest user.
 */
class Guest extends Users {
    private final String occupation;

    /**
     * Constructor for a guest.
     *
     * @param name guest's name
     * @param id guest's ID
     * @param phoneNumber guest's phone number
     * @param occupation guest's job or role
     */
    public Guest(String name, String id, String phoneNumber, String occupation) {
        super(name, id, phoneNumber);
        this.occupation = occupation;
        this.itemsLeft = 1;
        this.allowedTypes = new String[]{"normal", "referenced"};
        this.overdue = 7;
    }

    /**
     * @return guest's occupation
     */
    public String getOccupation() {
        return occupation;
    }
}
