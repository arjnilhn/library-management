package com.arjin.library.exception;

/** Base type for every error raised by the library domain. */
public abstract class LibraryException extends RuntimeException {
    protected LibraryException(String message) {
        super(message);
    }
}