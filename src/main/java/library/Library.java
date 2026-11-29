package library;

import java.time.LocalDate;
import java.util.*;

public class Library {
    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Copy> copies = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = books.get(isbn);
        if (book == null) throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        if (copies.containsKey(inventoryNumber))
            throw new IllegalArgumentException("Duplicate inventory number: " + inventoryNumber);
        copies.put(inventoryNumber, new Copy(inventoryNumber, book));
    }

    public void registerMember(Member member) {
        members.put(member.getNumber(), member);
    }

    public Copy findCopy(String inventoryNumber) {
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);
        return copy;
    }

    public Loan lend(String memberNumber, String inventoryNumber, LocalDate today) {
        Member member = members.get(memberNumber);
        if (member == null) throw new IllegalArgumentException("Unknown member: " + memberNumber);

        Copy copy = copies.get(inventoryNumber);
        if (copy == null) throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);

        if (!copy.isAvailable()) throw new IllegalStateException("Copy is not available");

        long activeLoans = loans.stream()
                .filter(Loan::isOpen)
                .filter(loan -> loan.getMember().getNumber().equals(memberNumber))
                .count();

        if (activeLoans >= 5) throw new IllegalStateException("Member already has 5 active loans");

        Loan loan = new Loan(member, copy, today);
        loans.add(loan);
        copy.setAvailable(false);
        return loan;
    }

    public void returnCopy(String inventoryNumber, LocalDate today) {
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);

        Loan openLoan = loans.stream()
                .filter(Loan::isOpen)
                .filter(loan -> loan.getCopy().getInventoryNumber().equals(inventoryNumber))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Copy has no open loan"));

        openLoan.close(today);
        copy.setAvailable(true);
    }

    public List<Book> searchByTitle(String keyword) {
        String searched = keyword.toLowerCase(Locale.ROOT);
        return books.values().stream()
                .filter(book -> book.getTitle().toLowerCase(Locale.ROOT).contains(searched))
                .toList();
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }
}
