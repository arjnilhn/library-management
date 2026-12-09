package com.arjin.library.exception;

public class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String itemId) {
        super("Item " + itemId + " is already on loan");
    }
}