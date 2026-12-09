package com.arjin.library.exception;

public class DuplicateItemException extends LibraryException {
    public DuplicateItemException(String itemId) {
        super("An item with id " + itemId + " already exists");
    }
}