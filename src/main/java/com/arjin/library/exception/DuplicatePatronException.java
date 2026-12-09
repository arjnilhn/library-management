package com.arjin.library.exception;

public class DuplicatePatronException extends LibraryException {
    public DuplicatePatronException(String patronId) {
        super("A patron with id " + patronId + " is already registered");
    }
}