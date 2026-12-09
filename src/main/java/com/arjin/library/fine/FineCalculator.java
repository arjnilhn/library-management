package com.arjin.library.fine;

import com.arjin.library.model.Loan;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Strategy for turning an overdue loan into a fine. */
public interface FineCalculator {

    /** The fine for the loan as of the given date. Zero if the loan is not overdue. */
    BigDecimal calculateFine(Loan loan, LocalDate onDate);
}