package com.arjin.library.event;

import com.arjin.library.model.Loan;
import com.arjin.library.model.Patron;

import java.math.BigDecimal;

/**
 * Observer: gets told when something happens in the library.
 * Every method has an empty default, so a listener only overrides the events it cares about.
 */
public interface LoanEventListener {

    default void onItemBorrowed(Loan loan) {
    }

    default void onItemReturned(Loan loan, BigDecimal fineCharged) {
    }

    default void onFinePaid(Patron patron, BigDecimal amountPaid) {
    }
}
