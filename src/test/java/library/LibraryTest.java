package library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {
    private static final String ISBN = "978-0-00-000001-1";
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
        library.addBook(new Book(ISBN, "Software Engineering", 2016));
        library.addCopy(ISBN, "C-001");
        library.registerMember(new Member("M-01", "First member"));
    }

    @Test
    void lendingMakesTheCopyUnavailable() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(library.findCopy("C-001").isAvailable());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
    }

    @Test
    void returningMakesCopyAvailableAndClosesLoan() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(5));
        assertTrue(library.findCopy("C-001").isAvailable());
        assertFalse(loan.isOpen());
        assertEquals(DAY.plusDays(5), loan.getReturnDate());
    }

    @Test
    void cannotLendUnavailableCopy() {
        library.lend("M-01", "C-001", DAY);
        assertThrows(IllegalStateException.class,
                () -> library.lend("M-01", "C-001", DAY));
    }

    @Test
    void unknownMemberAndCopyAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> library.lend("UNKNOWN", "C-001", DAY));
        assertThrows(IllegalArgumentException.class,
                () -> library.lend("M-01", "UNKNOWN", DAY));
    }

    @Test
    void memberCannotHaveMoreThanFiveOpenLoans() {
        for (int i = 2; i <= 6; i++) {
            String number = "C-00" + i;
            library.addCopy(ISBN, number);
            library.lend("M-01", number, DAY);
        }

        library.addCopy(ISBN, "C-007");

        assertThrows(IllegalStateException.class,
                () -> library.lend("M-01", "C-007", DAY));
    
    }

    @Test
    void loanIsLateOnlyAfterDueDateWhileOpen() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(loan.isLate(DAY.plusDays(14)));
        assertTrue(loan.isLate(DAY.plusDays(15)));
        library.returnCopy("C-001", DAY.plusDays(16));
        assertFalse(loan.isLate(DAY.plusDays(17)));
    }

    @Test
    void booksAreEqualWhenIsbnIsEqual() {
        Book first = new Book(ISBN, "First title", 2000);
        Book second = new Book(ISBN, "Another title", 2020);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void searchByTitleIgnoresCase() {
        assertEquals(1, library.searchByTitle("software").size());
        assertEquals(1, library.searchByTitle("ENGINEERING").size());
    }
}
