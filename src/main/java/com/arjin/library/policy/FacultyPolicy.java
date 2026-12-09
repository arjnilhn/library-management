package com.arjin.library.policy;

import java.math.BigDecimal;

public class FacultyPolicy implements PatronPolicy {

    private static final int BORROWING_LIMIT = 10;
    private static final BigDecimal DAILY_FINE = new BigDecimal("0.50");

    @Override
    public int getBorrowingLimit() {
        return BORROWING_LIMIT;
    }

    @Override
    public BigDecimal getDailyFine() {
        return DAILY_FINE;
    }
}