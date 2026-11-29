package library;

import java.util.Objects;

public class Copy {
    private final String inventoryNumber;
    private final Book book;
    private boolean available;

    public Copy(String inventoryNumber, Book book) {
        this.inventoryNumber = Objects.requireNonNull(inventoryNumber);
        this.book = Objects.requireNonNull(book);
        this.available = true;
    }

    public String getInventoryNumber() { return inventoryNumber; }
    public Book getBook() { return book; }
    public boolean isAvailable() { return available; }

    void setAvailable(boolean available) {
        this.available = available;
    }
}
