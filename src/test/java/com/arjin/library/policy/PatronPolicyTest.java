package com.arjin.library.policy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatronPolicyTest {

    private final PatronPolicy student = new StudentPolicy();
    private final PatronPolicy faculty = new FacultyPolicy();

    // ---------- borrowing limits ----------

    @Test
    void studentCanBorrowAtMostThreeItems() {
        assertEquals(3, student.getBorrowingLimit());
    }

    @Test
    void facultyCanBorrowAtMostTenItems() {
        assertEquals(10, faculty.getBorrowingLimit());
    }

    // ---------- daily fines ----------

    @Test
    void studentPaysOneLiraPerOverdueDay() {
        assertEquals(new BigDecimal("1.00"), student.getDailyFine());
    }

    @Test
    void facultyPaysHalfLiraPerOverdueDay() {
        assertEquals(new BigDecimal("0.50"), faculty.getDailyFine());
    }

    // ---------- allowsAnotherLoan ----------

    @Test
    void studentWithTwoLoansIsAllowedAnotherLoan() {
        assertTrue(student.allowsAnotherLoan(2));
    }

    @Test
    void studentWithThreeLoansIsNotAllowedAnotherLoan() {
        assertFalse(student.allowsAnotherLoan(3));
    }

    @Test
    void facultyWithThreeLoansIsStillAllowedAnotherLoan() {
        assertTrue(faculty.allowsAnotherLoan(3));
    }

    @Test
    void facultyWithTenLoansIsNotAllowedAnotherLoan() {
        assertFalse(faculty.allowsAnotherLoan(10));
    }
}