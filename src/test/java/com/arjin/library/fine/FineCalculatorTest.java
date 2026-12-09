package com.arjin.library.fine;

import com.arjin.library.exception.InvalidDateException;
import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.Dvd;
import com.arjin.library.model.Loan;
import com.arjin.library.model.Patron;
import com.arjin.library.policy.FacultyPolicy;
import com.arjin.library.policy.StudentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FineCalculatorTest {

    // A DVD borrowed on 1 December is due on 8 December.
    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 12, 1);
    private static final LocalDate DUE_DATE = LocalDate.of(2026, 12, 8);
    private static final LocalDate FIVE_DAYS_LATE = LocalDate.of(2026, 12, 13);

    private FineCalculator daily;
    private Loan studentLoan;
    private Loan facultyLoan;

    @BeforeEach
    void setUp() {
        daily = new DailyFineCalculator();
        Patron student = new Patron("S1", "Ayse", new StudentPolicy());
        Patron faculty = new Patron("F1", "Prof. Kaya", new FacultyPolicy());
        studentLoan = new Loan(new Dvd("D1", "Inception"), student, BORROW_DATE);
        facultyLoan = new Loan(new Dvd("D2", "Interstellar"), faculty, BORROW_DATE);
    }

    // ---------- DailyFineCalculator ----------

    @Test
    void noFineIsChargedOnTheDueDate() {
        assertEquals(new BigDecimal("0.00"), daily.calculateFine(studentLoan, DUE_DATE));
    }

    @Test
    void studentPaysOneLiraForEachOverdueDay() {
        assertEquals(new BigDecimal("5.00"), daily.calculateFine(studentLoan, FIVE_DAYS_LATE));
    }

    @Test
    void facultyPaysHalfALiraForEachOverdueDay() {
        assertEquals(new BigDecimal("2.50"), daily.calculateFine(facultyLoan, FIVE_DAYS_LATE));
    }

    @Test
    void fineStopsGrowingOnceTheItemIsReturned() {
        studentLoan.markReturned(LocalDate.of(2026, 12, 10));
        assertEquals(new BigDecimal("2.00"), daily.calculateFine(studentLoan, LocalDate.of(2026, 12, 31)));
    }

    @Test
    void calculatingFineForNullLoanThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> daily.calculateFine(null, FIVE_DAYS_LATE));
    }

    @Test
    void calculatingFineForDateBeforeBorrowDateThrowsInvalidDateException() {
        assertThrows(InvalidDateException.class,
                () -> daily.calculateFine(studentLoan, LocalDate.of(2026, 11, 1)));
    }

    // ---------- CappedFineCalculator (decorator) ----------

    @Test
    void cappedCalculatorKeepsFinesBelowTheCapUnchanged() {
        FineCalculator capped = new CappedFineCalculator(daily, new BigDecimal("10"));
        assertEquals(new BigDecimal("5.00"), capped.calculateFine(studentLoan, FIVE_DAYS_LATE));
    }

    @Test
    void cappedCalculatorLimitsFinesAboveTheCap() {
        FineCalculator capped = new CappedFineCalculator(daily, new BigDecimal("3"));
        assertEquals(new BigDecimal("3.00"), capped.calculateFine(studentLoan, FIVE_DAYS_LATE));
    }

    @Test
    void creatingCappedCalculatorWithNegativeCapThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> new CappedFineCalculator(daily, new BigDecimal("-1")));
    }

    @Test
    void creatingCappedCalculatorWithoutInnerCalculatorThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> new CappedFineCalculator(null, new BigDecimal("10")));
    }
}