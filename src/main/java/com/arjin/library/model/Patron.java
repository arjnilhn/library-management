package com.arjin.library.model;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.exception.InvalidPaymentException;
import com.arjin.library.policy.PatronPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A library member. The rules that depend on the patron type
 * (borrowing limit, daily fine) come from the PatronPolicy strategy.
 */
public class Patron {

    private final String id;
    private final String name;
    private PatronPolicy policy;
    private BigDecimal fineBalance = money(BigDecimal.ZERO);

    public Patron(String id, String name, PatronPolicy policy) {
        if (id == null || id.isBlank()) {
            throw new InvalidInputException("Patron id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Patron name must not be blank");
        }
        if (policy == null) {
            throw new InvalidInputException("Patron policy must not be null");
        }
        this.id = id;
        this.name = name;
        this.policy = policy;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public PatronPolicy getPolicy() {
        return policy;
    }

    public BigDecimal getFineBalance() {
        return fineBalance;
    }

    /** Switches the rules for this patron, e.g. a student who becomes faculty. */
    public void changePolicy(PatronPolicy newPolicy) {
        if (newPolicy == null) {
            throw new InvalidInputException("Patron policy must not be null");
        }
        this.policy = newPolicy;
    }

    public boolean hasUnpaidFines() {
        return fineBalance.signum() > 0;
    }

    /** Adds a fine to the balance. A zero fine is allowed and changes nothing. */
    public void addFine(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new InvalidInputException("Fine amount must not be negative");
        }
        fineBalance = money(fineBalance.add(amount));
    }

    /** Pays part or all of the outstanding fines. */
    public void payFine(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidPaymentException("Payment amount must be positive");
        }
        if (amount.compareTo(fineBalance) > 0) {
            throw new InvalidPaymentException(
                    "Payment of " + amount + " TL exceeds outstanding fines of " + fineBalance + " TL");
        }
        fineBalance = money(fineBalance.subtract(amount));
    }

    /** Keeps every amount with exactly two decimals, e.g. 3 -> 3.00. */
    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}