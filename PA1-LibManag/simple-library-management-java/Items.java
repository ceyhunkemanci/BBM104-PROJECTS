/**
 * Represents a general item in the library.
 */
public class Items {
    private final String id;
    private final String name;
    private final String type;
    private boolean isAvailable;
    private Users borrowedBy;
    private String borrowDate;

    /**
     * Constructor for an item.
     *
     * @param id item ID
     * @param name item name
     * @param type item type (Book, Magazine, etc.)
     */
    public Items(String id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.isAvailable = true;
    }

    /**
     * @return item name
     */
    public String getName() {
        return name;
    }

    /**
     * @return item type
     */
    public String getType() {
        return type;
    }

    /**
     * @return true if item is available
     */
    public boolean isAvailable() {
        return isAvailable;
    }

    /**
     * Sets availability of the item.
     *
     * @param isAvailable true if available
     */
    public void setAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    /**
     * @return user who borrowed the item
     */
    public Users getBorrowedBy() {
        return borrowedBy;
    }

    /**
     * Sets the user who borrowed the item.
     *
     * @param borrowedBy user who borrowed it
     */
    public void setBorrowedBy(Users borrowedBy) {
        this.borrowedBy = borrowedBy;
    }

    /**
     * @return date when item was borrowed
     */
    public String getBorrowDate() {
        return borrowDate;
    }

    /**
     * Sets the borrow date of the item.
     *
     * @param borrowDate borrow date
     */
    public void setBorrowDate(String borrowDate) {
        this.borrowDate = borrowDate;
    }
}

/**
 * Represents a book in the library.
 */
class Book extends Items {
    private final String author;
    private final String genre;

    /**
     * Constructor for a book.
     *
     * @param id book ID
     * @param name book name
     * @param author book author
     * @param genre book genre
     * @param type item type
     */
    public Book(String id, String name, String author, String genre, String type) {
        super(id, name, type);
        this.author = author;
        this.genre = genre;
    }

    /**
     * @return book author
     */
    public String getAuthor() {
        return author;
    }

    /**
     * @return book genre
     */
    public String getGenre() {
        return genre;
    }
}

/**
 * Represents a magazine in the library.
 */
class Magazine extends Items {
    private final String publisher;
    private final String category;

    /**
     * Constructor for a magazine.
     *
     * @param id magazine ID
     * @param name magazine name
     * @param publisher magazine publisher
     * @param category magazine category
     * @param type item type
     */
    public Magazine(String id, String name, String publisher, String category, String type) {
        super(id, name, type);
        this.publisher = publisher;
        this.category = category;
    }

    /**
     * @return magazine publisher
     */
    public String getPublisher() {
        return publisher;
    }

    /**
     * @return magazine category
     */
    public String getCategory() {
        return category;
    }
}

/**
 * Represents a DVD in the library.
 */
class Dvd extends Items {
    private final String directory;
    private final String category;
    private final String runtime;

    /**
     * Constructor for a DVD.
     *
     * @param id DVD ID
     * @param name DVD name
     * @param directory DVD director
     * @param category DVD category
     * @param runtime DVD runtime
     * @param type item type
     */
    public Dvd(String id, String name, String directory, String category, String runtime, String type) {
        super(id, name, type);
        this.directory = directory;
        this.category = category;
        this.runtime = runtime;
    }

    /**
     * @return DVD director
     */
    public String getDirectory() {
        return directory;
    }

    /**
     * @return DVD category
     */
    public String getCategory() {
        return category;
    }

    /**
     * @return DVD runtime
     */
    public String getRuntime() {
        return runtime;
    }
}
