package com.arjin.library.exception;

public class ItemNotFoundException extends LibraryException {
    public ItemNotFoundException(String itemId) {
        super("No item found with id: " + itemId);
    }
}