package com.arjin.library.service;

import com.arjin.library.exception.BorrowingLimitExceededException;
import com.arjin.library.exception.InvalidDateException;
import com.arjin.library.exception.ItemNotAvailableException;
import com.arjin.library.exception.ItemNotFoundException;
import com.arjin.library.exception.PatronNotFoundException;
import com.arjin.library.exception.UnpaidFinesException;
import com.arjin.library.fine.DailyFineCalculator;
import com.arjin.library.model.Book;
import com.arjin.library.model.Dvd;
import com.arjin.library.model.Loan;
import com.arjin.library.model.Magazine;
import com.arjin.library.model.Patron;
import com.arjin.library.policy.FacultyPolicy;
import com.arjin.library.policy.StudentPolicy;
import com.arjin.library.repository.InMemoryItemRepository;
import com.arjin.library.repository.InMemoryLoanRepository;
import com.arjin.library.repository.InMemoryPatronRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryBorrowingTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 12, 1);

    private Library library;
    private Patron student;
    private Patron faculty;

    @BeforeEach
    void setUp() {
        library = new Library(
                new InMemoryItemRepository(),
                new InMemoryPatronRepository(),
                new InMemoryLoanRepository(),
                new DailyFineCalculator());

        student = new Patron("S1", "Ayse", new StudentPolicy());
        faculty = new Patron("F1", "Prof. Kaya", new FacultyPolicy());
        library.registerPatron(student);
        library.registerPatron(faculty);

        library.addItem(new Book("B1", "Clean Code", "Robert C. Martin"));
        library.addItem(new Book("B2", "Effective Java", "Joshua Bloch"));
        library.addItem(new Dvd("D1", "Inception"));
        library.addItem(new Magazine("M1", "National Geographic"));
    }

    // ---------- isAvailable ----------

    @Test
    void newItemIsAvailable() {
        assertTrue(library.isAvailable("B1"));
    }

    @Test
    void borrowedItemIsNotAvailable() {
        library.borrow("S1", "B1", DAY_1);
        assertFalse(library.isAvailable("B1"));
    }

    @Test
    void checkingAvailabilityOfUnknownItemThrowsItemNotFoundException() {
        assertThrows(ItemNotFoundException.class, () -> library.isAvailable("NOPE"));
    }

    // ---------- borrow: success ----------

    @Test
    void borrowingBookGivesTwentyOneDayDueDate() {
        Loan loan = library.borrow("S1", "B1", DAY_1);
        assertEquals(LocalDate.of(2026, 12, 22), loan.getDueDate());
    }

    @Test
    void borrowingDvdGivesSevenDayDueDate() {
        Loan loan = library.borrow("S1", "D1", DAY_1);
        assertEquals(LocalDate.of(2026, 12, 8), loan.getDueDate());
    }

    @Test
    void facultyCanBorrowMoreItemsThanTheStudentLimit() {
        library.borrow("F1", "B1", DAY_1);
        library.borrow("F1", "B2", DAY_1);
        library.borrow("F1", "D1", DAY_1);
        library.borrow("F1", "M1", DAY_1);
        assertEquals(4, library.getActiveLoans("F1").size());
    }

    // ---------- borrow: failures ----------

    @Test
    void borrowingItemThatIsAlreadyOnLoanThrowsItemNotAvailableException() {
        library.borrow("S1", "B1", DAY_1);
        assertThrows(ItemNotAvailableException.class, () -> library.borrow("F1", "B1", DAY_1));
    }

    @Test
    void studentBorrowingAFourthItemThrowsBorrowingLimitExceededException() {
        library.borrow("S1", "B1", DAY_1);
        library.borrow("S1", "B2", DAY_1);
        library.borrow("S1", "D1", DAY_1);
        assertThrows(BorrowingLimitExceededException.class, () -> library.borrow("S1", "M1", DAY_1));
    }

    @Test
    void patronWithUnpaidFinesCannotBorrow() {
        student.addFine(new BigDecimal("2.00"));
        assertThrows(UnpaidFinesException.class, () -> library.borrow("S1", "B1", DAY_1));
    }

    @Test
    void borrowingWithUnknownPatronThrowsPatronNotFoundException() {
        assertThrows(PatronNotFoundException.class, () -> library.borrow("NOPE", "B1", DAY_1));
    }

    @Test
    void borrowingUnknownItemThrowsItemNotFoundException() {
        assertThrows(ItemNotFoundException.class, () -> library.borrow("S1", "NOPE", DAY_1));
    }

    @Test
    void borrowingWithoutDateThrowsInvalidDateException() {
        assertThrows(InvalidDateException.class, () -> library.borrow("S1", "B1", null));
    }

    // ---------- getActiveLoans ----------

    @Test
    void getActiveLoansListsTheItemsThePatronHolds() {
        Loan loan = library.borrow("S1", "D1", DAY_1);
        assertEquals(List.of(loan), library.getActiveLoans("S1"));
    }

    @Test
    void getActiveLoansOfUnknownPatronThrowsPatronNotFoundException() {
        assertThrows(PatronNotFoundException.class, () -> library.getActiveLoans("NOPE"));
    }
}