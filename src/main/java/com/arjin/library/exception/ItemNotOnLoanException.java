package com.arjin.library.exception;

public class ItemNotOnLoanException extends LibraryException {
    public ItemNotOnLoanException(String itemId) {
        super("Item " + itemId + " is not currently on loan");
    }
}