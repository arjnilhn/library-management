package com.arjin.library.event;

import com.arjin.library.model.Loan;
import com.arjin.library.model.Patron;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A concrete observer that keeps running totals for the library.
 * The Library does not know this class exists; it only talks to LoanEventListener.
 */
public class LibraryStatistics implements LoanEventListener {

    private int borrowCount;
    private int returnCount;
    private int lateReturnCount;
    private BigDecimal totalFinesCharged = money(BigDecimal.ZERO);
    private BigDecimal totalFinesPaid = money(BigDecimal.ZERO);

    @Override
    public void onItemBorrowed(Loan loan) {
        borrowCount++;
    }

    @Override
    public void onItemReturned(Loan loan, BigDecimal fineCharged) {
        returnCount++;
        if (fineCharged.signum() > 0) {
            lateReturnCount++;
            totalFinesCharged = money(totalFinesCharged.add(fineCharged));
        }
    }

    @Override
    public void onFinePaid(Patron patron, BigDecimal amountPaid) {
        totalFinesPaid = money(totalFinesPaid.add(amountPaid));
    }

    public int getBorrowCount() {
        return borrowCount;
    }

    public int getReturnCount() {
        return returnCount;
    }

    public int getLateReturnCount() {
        return lateReturnCount;
    }

    public BigDecimal getTotalFinesCharged() {
        return totalFinesCharged;
    }

    public BigDecimal getTotalFinesPaid() {
        return totalFinesPaid;
    }

    /** Fines that were charged but not paid yet, across all patrons. */
    public BigDecimal getOutstandingFines() {
        return money(totalFinesCharged.subtract(totalFinesPaid));
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
