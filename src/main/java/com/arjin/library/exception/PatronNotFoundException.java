package com.arjin.library.exception;

public class PatronNotFoundException extends LibraryException {
    public PatronNotFoundException(String patronId) {
        super("No patron found with id: " + patronId);
    }
}