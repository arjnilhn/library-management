package com.arjin.library.model;

import com.arjin.library.exception.InvalidDateException;
import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.exception.ItemNotOnLoanException;
import com.arjin.library.policy.StudentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanTest {

    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 12, 1);
    private static final LocalDate DVD_DUE_DATE = LocalDate.of(2026, 12, 8);

    private Patron patron;
    private Dvd dvd;
    private Loan loan;

    @BeforeEach
    void setUp() {
        patron = new Patron("P1", "Ayse", new StudentPolicy());
        dvd = new Dvd("D1", "Inception");
        loan = new Loan(dvd, patron, BORROW_DATE);
    }

    // ---------- creation ----------

    @Test
    void dueDateIsBasedOnTheItemLoanPeriod() {
        assertEquals(DVD_DUE_DATE, loan.getDueDate());
    }

    @Test
    void newLoanIsActiveAndHasNoReturnDate() {
        assertTrue(loan.isActive());
        assertEquals(Optional.empty(), loan.getReturnDate());
    }

    @Test
    void creatingLoanWithNullItemThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Loan(null, patron, BORROW_DATE));
    }

    @Test
    void creatingLoanWithNullPatronThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Loan(dvd, null, BORROW_DATE));
    }

    @Test
    void creatingLoanWithNullBorrowDateThrowsInvalidDateException() {
        assertThrows(InvalidDateException.class, () -> new Loan(dvd, patron, null));
    }

    // ---------- markReturned ----------

    @Test
    void markReturnedClosesTheLoanAndStoresTheDate() {
        loan.markReturned(LocalDate.of(2026, 12, 5));
        assertFalse(loan.isActive());
        assertEquals(Optional.of(LocalDate.of(2026, 12, 5)), loan.getReturnDate());
    }

    @Test
    void markReturnedTwiceThrowsItemNotOnLoanException() {
        loan.markReturned(LocalDate.of(2026, 12, 5));
        assertThrows(ItemNotOnLoanException.class, () -> loan.markReturned(LocalDate.of(2026, 12, 6)));
    }

    @Test
    void markReturnedBeforeBorrowDateThrowsInvalidDateException() {
        assertThrows(InvalidDateException.class, () -> loan.markReturned(LocalDate.of(2026, 11, 30)));
    }

    // ---------- overdue ----------

    @Test
    void loanIsNotOverdueOnItsDueDate() {
        assertFalse(loan.isOverdue(DVD_DUE_DATE));
        assertEquals(0, loan.daysOverdue(DVD_DUE_DATE));
    }

    @Test
    void loanIsOverdueTheDayAfterItsDueDate() {
        assertTrue(loan.isOverdue(DVD_DUE_DATE.plusDays(1)));
    }

    @Test
    void daysOverdueCountsDaysPastTheDueDate() {
        assertEquals(5, loan.daysOverdue(LocalDate.of(2026, 12, 13)));
    }

    @Test
    void daysOverdueStopsCountingAtTheReturnDate() {
        loan.markReturned(LocalDate.of(2026, 12, 10));
        assertEquals(2, loan.daysOverdue(LocalDate.of(2026, 12, 20)));
    }

    @Test
    void daysOverdueWithDateBeforeBorrowDateThrowsInvalidDateException() {
        assertThrows(InvalidDateException.class, () -> loan.daysOverdue(LocalDate.of(2026, 11, 1)));
    }
}