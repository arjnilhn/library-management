package com.arjin.library.event;

import com.arjin.library.model.Dvd;
import com.arjin.library.model.Loan;
import com.arjin.library.model.Patron;
import com.arjin.library.policy.StudentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LibraryStatisticsTest {

    private LibraryStatistics statistics;
    private Patron ayse;
    private Loan loan;

    @BeforeEach
    void setUp() {
        statistics = new LibraryStatistics();
        ayse = new Patron("S1", "Ayse", new StudentPolicy());
        loan = new Loan(new Dvd("D1", "Inception"), ayse, LocalDate.of(2026, 12, 1));
    }

    @Test
    void newStatisticsStartAtZero() {
        assertEquals(0, statistics.getBorrowCount());
        assertEquals(0, statistics.getReturnCount());
        assertEquals(new BigDecimal("0.00"), statistics.getOutstandingFines());
    }

    @Test
    void eachBorrowEventIsCounted() {
        statistics.onItemBorrowed(loan);
        statistics.onItemBorrowed(loan);
        assertEquals(2, statistics.getBorrowCount());
    }

    @Test
    void onTimeReturnIsCountedButNotAsLate() {
        statistics.onItemReturned(loan, new BigDecimal("0.00"));
        assertEquals(1, statistics.getReturnCount());
        assertEquals(0, statistics.getLateReturnCount());
    }

    @Test
    void lateReturnAddsToTheChargedFines() {
        statistics.onItemReturned(loan, new BigDecimal("5.00"));
        assertEquals(1, statistics.getLateReturnCount());
        assertEquals(new BigDecimal("5.00"), statistics.getTotalFinesCharged());
    }

    @Test
    void paymentsReduceTheOutstandingFines() {
        statistics.onItemReturned(loan, new BigDecimal("5.00"));
        statistics.onFinePaid(ayse, new BigDecimal("2.00"));
        assertEquals(new BigDecimal("2.00"), statistics.getTotalFinesPaid());
        assertEquals(new BigDecimal("3.00"), statistics.getOutstandingFines());
    }
}
