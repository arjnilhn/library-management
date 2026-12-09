package com.arjin.library.service;

import com.arjin.library.exception.InvalidDateException;
import com.arjin.library.exception.ItemNotFoundException;
import com.arjin.library.exception.ItemNotOnLoanException;
import com.arjin.library.fine.CappedFineCalculator;
import com.arjin.library.fine.DailyFineCalculator;
import com.arjin.library.model.Dvd;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryReturnTest {

    // A DVD borrowed on 1 December is due on 8 December.
    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 12, 1);
    private static final LocalDate DUE_DATE = LocalDate.of(2026, 12, 8);
    private static final LocalDate FIVE_DAYS_LATE = LocalDate.of(2026, 12, 13);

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
        library.addItem(new Dvd("D1", "Inception"));
        library.addItem(new Dvd("D2", "Interstellar"));
    }

    // ---------- on time ----------

    @Test
    void returningOnTimeChargesNoFine() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertEquals(new BigDecimal("0.00"), library.returnItem("D1", DUE_DATE));
        assertFalse(student.hasUnpaidFines());
    }

    @Test
    void returnedItemBecomesAvailableAgain() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.returnItem("D1", DUE_DATE);
        assertTrue(library.isAvailable("D1"));
    }

    @Test
    void returnedItemNoLongerCountsAsAnActiveLoan() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.returnItem("D1", DUE_DATE);
        assertTrue(library.getActiveLoans("S1").isEmpty());
    }

    // ---------- late ----------

    @Test
    void returningLateAddsTheStudentFineToTheBalance() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertEquals(new BigDecimal("5.00"), library.returnItem("D1", FIVE_DAYS_LATE));
        assertEquals(new BigDecimal("5.00"), student.getFineBalance());
    }

    @Test
    void returningLateAddsTheLowerFacultyFineToTheBalance() {
        library.borrow("F1", "D1", BORROW_DATE);
        library.returnItem("D1", FIVE_DAYS_LATE);
        assertEquals(new BigDecimal("2.50"), faculty.getFineBalance());
    }

    @Test
    void finesFromSeveralLateReturnsAddUp() {
        library.borrow("F1", "D1", BORROW_DATE);
        library.borrow("F1", "D2", BORROW_DATE);
        library.returnItem("D1", FIVE_DAYS_LATE);
        library.returnItem("D2", FIVE_DAYS_LATE);
        assertEquals(new BigDecimal("5.00"), faculty.getFineBalance());
    }

    @Test
    void libraryUsesWhicheverFineCalculatorItIsGiven() {
        Library cappedLibrary = new Library(
                new InMemoryItemRepository(),
                new InMemoryPatronRepository(),
                new InMemoryLoanRepository(),
                new CappedFineCalculator(new DailyFineCalculator(), new BigDecimal("3")));
        Patron ali = new Patron("S2", "Ali", new StudentPolicy());
        cappedLibrary.registerPatron(ali);
        cappedLibrary.addItem(new Dvd("D1", "Inception"));
        cappedLibrary.borrow("S2", "D1", BORROW_DATE);

        assertEquals(new BigDecimal("3.00"), cappedLibrary.returnItem("D1", FIVE_DAYS_LATE));
    }

    // ---------- failures ----------

    @Test
    void returningItemThatIsNotOnLoanThrowsItemNotOnLoanException() {
        assertThrows(ItemNotOnLoanException.class, () -> library.returnItem("D1", DUE_DATE));
    }

    @Test
    void returningTheSameItemTwiceThrowsItemNotOnLoanException() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.returnItem("D1", DUE_DATE);
        assertThrows(ItemNotOnLoanException.class, () -> library.returnItem("D1", DUE_DATE));
    }

    @Test
    void returningUnknownItemThrowsItemNotFoundException() {
        assertThrows(ItemNotFoundException.class, () -> library.returnItem("NOPE", DUE_DATE));
    }

    @Test
    void returningBeforeTheBorrowDateThrowsInvalidDateException() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertThrows(InvalidDateException.class, () -> library.returnItem("D1", LocalDate.of(2026, 11, 30)));
    }

    @Test
    void returningWithoutDateThrowsInvalidDateException() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertThrows(InvalidDateException.class, () -> library.returnItem("D1", null));
    }
}