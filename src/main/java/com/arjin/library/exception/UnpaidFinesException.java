package com.arjin.library.exception;

import java.math.BigDecimal;

public class UnpaidFinesException extends LibraryException {
    public UnpaidFinesException(String patronId, BigDecimal balance) {
        super("Patron " + patronId + " cannot borrow with unpaid fines of " + balance + " TL");
    }
}