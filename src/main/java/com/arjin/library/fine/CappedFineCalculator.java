package com.arjin.library.fine;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.Loan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Decorator: wraps another FineCalculator and never lets the fine go above a maximum.
 * The wrapped calculator is not changed at all.
 */
public class CappedFineCalculator implements FineCalculator {

    private final FineCalculator inner;
    private final BigDecimal maxFine;

    public CappedFineCalculator(FineCalculator inner, BigDecimal maxFine) {
        if (inner == null) {
            throw new InvalidInputException("Wrapped fine calculator must not be null");
        }
        if (maxFine == null || maxFine.signum() < 0) {
            throw new InvalidInputException("Maximum fine must not be negative");
        }
        this.inner = inner;
        this.maxFine = maxFine.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateFine(Loan loan, LocalDate onDate) {
        return inner.calculateFine(loan, onDate).min(maxFine);
    }
}