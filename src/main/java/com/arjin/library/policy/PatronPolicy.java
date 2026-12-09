package com.arjin.library.policy;

import java.math.BigDecimal;

/**
 * Strategy for the rules that depend on the patron type:
 * how many items they may borrow and how much they pay per overdue day.
 */
public interface PatronPolicy {

    /** Maximum number of items the patron may have on loan at the same time. */
    int getBorrowingLimit();

    /** Fine charged for each day an item is overdue. */
    BigDecimal getDailyFine();

    /** True if a patron who already has the given number of active loans may borrow one more. */
    default boolean allowsAnotherLoan(int activeLoanCount) {
        return activeLoanCount < getBorrowingLimit();
    }
}