package com.arjin.library.model;

import com.arjin.library.exception.InvalidDateException;
import com.arjin.library.exception.InvalidInputException;

import java.time.LocalDate;

/**
 * Base class for everything the library can lend.
 * Each subtype decides its own loan period (polymorphism instead of if/else on type).
 */
public abstract class LibraryItem {

    private final String id;
    private final String title;

    protected LibraryItem(String id, String title) {
        if (id == null || id.isBlank()) {
            throw new InvalidInputException("Item id must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new InvalidInputException("Item title must not be blank");
        }
        this.id = id;
        this.title = title;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    /** How many days this kind of item can be kept. */
    public abstract int getLoanPeriodDays();

    /** Due date for a loan that starts on the given date. */
    public LocalDate calculateDueDate(LocalDate borrowDate) {
        if (borrowDate == null) {
            throw new InvalidDateException("Borrow date must not be null");
        }
        return borrowDate.plusDays(getLoanPeriodDays());
    }
}