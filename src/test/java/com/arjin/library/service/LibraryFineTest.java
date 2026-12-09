package com.arjin.library.service;

import com.arjin.library.exception.InvalidDateException;
import com.arjin.library.exception.InvalidPaymentException;
import com.arjin.library.exception.ItemNotFoundException;
import com.arjin.library.exception.ItemNotOnLoanException;
import com.arjin.library.exception.PatronNotFoundException;
import com.arjin.library.fine.DailyFineCalculator;
import com.arjin.library.model.Dvd;
import com.arjin.library.model.Patron;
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

class LibraryFineTest {

    // A DVD borrowed on 1 December is due on 8 December.
    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 12, 1);
    private static final LocalDate DUE_DATE = LocalDate.of(2026, 12, 8);
    private static final LocalDate FIVE_DAYS_LATE = LocalDate.of(2026, 12, 13);

    private Library library;
    private Patron student;

    @BeforeEach
    void setUp() {
        library = new Library(
                new InMemoryItemRepository(),
                new InMemoryPatronRepository(),
                new InMemoryLoanRepository(),
                new DailyFineCalculator());

        student = new Patron("S1", "Ayse", new StudentPolicy());
        library.registerPatron(student);
        library.addItem(new Dvd("D1", "Inception"));
        library.addItem(new Dvd("D2", "Interstellar"));
    }

    // ---------- calculateFine ----------

    @Test
    void calculateFineIsZeroBeforeTheDueDatePasses() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertEquals(new BigDecimal("0.00"), library.calculateFine("D1", DUE_DATE));
    }

    @Test
    void calculateFineShowsTheCurrentFineOfALateItem() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertEquals(new BigDecimal("5.00"), library.calculateFine("D1", FIVE_DAYS_LATE));
    }

    @Test
    void calculateFineDoesNotChargeThePatron() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.calculateFine("D1", FIVE_DAYS_LATE);
        assertFalse(student.hasUnpaidFines());
    }

    @Test
    void calculatingFineForItemNotOnLoanThrowsItemNotOnLoanException() {
        assertThrows(ItemNotOnLoanException.class, () -> library.calculateFine("D1", FIVE_DAYS_LATE));
    }

    @Test
    void calculatingFineForUnknownItemThrowsItemNotFoundException() {
        assertThrows(ItemNotFoundException.class, () -> library.calculateFine("NOPE", FIVE_DAYS_LATE));
    }

    @Test
    void calculatingFineWithoutDateThrowsInvalidDateException() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertThrows(InvalidDateException.class, () -> library.calculateFine("D1", null));
    }

    // ---------- payFine ----------

    @Test
    void payingPartOfTheFineReturnsWhatIsStillOwed() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.returnItem("D1", FIVE_DAYS_LATE);
        assertEquals(new BigDecimal("3.00"), library.payFine("S1", new BigDecimal("2.00")));
    }

    @Test
    void payingTheWholeFineLetsThePatronBorrowAgain() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.returnItem("D1", FIVE_DAYS_LATE);
        library.payFine("S1", new BigDecimal("5.00"));

        library.borrow("S1", "D2", FIVE_DAYS_LATE);
        assertFalse(library.isAvailable("D2"));
    }

    @Test
    void payingMoreThanTheFineThrowsInvalidPaymentException() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.returnItem("D1", FIVE_DAYS_LATE);
        assertThrows(InvalidPaymentException.class, () -> library.payFine("S1", new BigDecimal("10.00")));
    }

    @Test
    void payingWhenNothingIsOwedThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> library.payFine("S1", new BigDecimal("1.00")));
    }

    @Test
    void payingANegativeAmountThrowsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> library.payFine("S1", new BigDecimal("-5")));
    }

    @Test
    void payingFineForUnknownPatronThrowsPatronNotFoundException() {
        assertThrows(PatronNotFoundException.class, () -> library.payFine("NOPE", new BigDecimal("1.00")));
    }
}
