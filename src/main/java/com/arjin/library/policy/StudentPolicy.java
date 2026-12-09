package com.arjin.library.policy;

import java.math.BigDecimal;

public class StudentPolicy implements PatronPolicy {

    private static final int BORROWING_LIMIT = 3;
    private static final BigDecimal DAILY_FINE = new BigDecimal("1.00");

    @Override
    public int getBorrowingLimit() {
        return BORROWING_LIMIT;
    }

    @Override
    public BigDecimal getDailyFine() {
        return DAILY_FINE;
    }
}