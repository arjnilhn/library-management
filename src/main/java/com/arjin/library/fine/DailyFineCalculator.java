package com.arjin.library.fine;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.Loan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Fine = overdue days x the daily fine of the patron's policy. */
public class DailyFineCalculator implements FineCalculator {

    @Override
    public BigDecimal calculateFine(Loan loan, LocalDate onDate) {
        if (loan == null) {
            throw new InvalidInputException("Loan must not be null");
        }
        long overdueDays = loan.daysOverdue(onDate);
        BigDecimal dailyFine = loan.getPatron().getPolicy().getDailyFine();
        return dailyFine.multiply(BigDecimal.valueOf(overdueDays))
                .setScale(2, RoundingMode.HALF_UP);
    }
}