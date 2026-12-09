package com.arjin.library.exception;

public class BorrowingLimitExceededException extends LibraryException {
    public BorrowingLimitExceededException(String patronId, int limit) {
        super("Patron " + patronId + " has reached the borrowing limit of " + limit + " items");
    }
}