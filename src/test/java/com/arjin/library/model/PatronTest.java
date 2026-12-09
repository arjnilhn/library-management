package com.arjin.library.model;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.exception.InvalidPaymentException;
import com.arjin.library.policy.FacultyPolicy;
import com.arjin.library.policy.StudentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatronTest {

    private Patron student;

    @BeforeEach
    void setUp() {
        student = new Patron("P1", "Ayse", new StudentPolicy());
    }

    // ---------- creation ----------

    @Test
    void creatingPatronWithBlankIdThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Patron(" ", "Ayse", new StudentPolicy()));
    }

    @Test
    void creatingPatronWithBlankNameThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Patron("P1", "", new StudentPolicy()));
    }

    @Test
    void creatingPatronWithNullPolicyThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Patron("P1", "Ayse", null));
    }

    @Test
    void newPatronHasNoUnpaidFines() {
        assertFalse(student.hasUnpaidFines());
        assertEquals(new BigDecimal("0.00"), student.getFineBalance());
    }

    // ---------- changePolicy ----------

    @Test
    void changePolicyAppliesTheNewBorrowingLimit() {
        student.changePolicy(new FacultyPolicy());
        assertEquals(10, student.getPolicy().getBorrowingLimit());
    }

    @Test
    void changePolicyToNullThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> student.changePolicy(null));
    }

    // ---------- addFine ----------

    @Test
    void addFineIncreasesTheBalance() {
        student.addFine(new BigDecimal("3"));
        assertEquals(new BigDecimal("3.00"), student.getFineBalance());
        assertTrue(student.hasUnpaidFines());
    }

    @Test
    void addFineOfZeroLeavesPatronWithoutFines() {
        student.addFine(BigDecimal.ZERO);
        assertFalse(student.hasUnpaidFines());
    }

    @Test
    void addFineWithNegativeAmountThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> student.addFine(new BigDecimal("-1")));
    }

    // ---------- payFine ----------

    @Test
    void payFinePartiallyReducesTheBalance() {
        student.addFine(new BigDecimal("5.00"));
        student.payFine(new BigDecimal("2.00"));
        assertEquals(new BigDecimal("3.00"), student.getFineBalance());
    }

    @Test
    void payFineOfFullBalanceClearsAllFines() {
        student.addFine(new BigDecimal("5.00"));
        student.payFine(new BigDecimal("5.00"));
        assertFalse(student.hasUnpaidFines());
    }

    @Test
    void payFineWithZeroAmountThrowsInvalidPaymentException() {
        student.addFine(new BigDecimal("5.00"));
        assertThrows(InvalidPaymentException.class, () -> student.payFine(BigDecimal.ZERO));
    }

    @Test
    void payFineMoreThanBalanceThrowsInvalidPaymentException() {
        student.addFine(new BigDecimal("5.00"));
        assertThrows(InvalidPaymentException.class, () -> student.payFine(new BigDecimal("6.00")));
    }
}