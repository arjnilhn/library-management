package com.arjin.library.model;

import com.arjin.library.exception.InvalidDateException;
import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.exception.ItemNotOnLoanException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * One patron borrowing one item. This is the "relationship that became an object"
 * (like Enrollment in week 2): the dates belong to the loan, not to the item or the patron.
 */
public class Loan {

    private final LibraryItem item;
    private final Patron patron;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(LibraryItem item, Patron patron, LocalDate borrowDate) {
        if (item == null) {
            throw new InvalidInputException("Loan item must not be null");
        }
        if (patron == null) {
            throw new InvalidInputException("Loan patron must not be null");
        }
        if (borrowDate == null) {
            throw new InvalidDateException("Borrow date must not be null");
        }
        this.item = item;
        this.patron = patron;
        this.borrowDate = borrowDate;
        this.dueDate = item.calculateDueDate(borrowDate);
    }

    public LibraryItem getItem() {
        return item;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /** Empty while the item is still on loan. */
    public Optional<LocalDate> getReturnDate() {
        return Optional.ofNullable(returnDate);
    }

    public boolean isActive() {
        return returnDate == null;
    }

    /** Closes the loan on the given date. */
    public void markReturned(LocalDate date) {
        if (!isActive()) {
            throw new ItemNotOnLoanException(item.getId());
        }
        requireNotBeforeBorrowDate(date);
        this.returnDate = date;
    }

    /**
     * Number of days past the due date, measured on the given date.
     * After the item is returned the count stops at the return date.
     */
    public long daysOverdue(LocalDate onDate) {
        requireNotBeforeBorrowDate(onDate);
        LocalDate end = isActive() ? onDate : returnDate;
        long days = ChronoUnit.DAYS.between(dueDate, end);
        return Math.max(0, days);
    }

    public boolean isOverdue(LocalDate onDate) {
        return daysOverdue(onDate) > 0;
    }

    private void requireNotBeforeBorrowDate(LocalDate date) {
        if (date == null) {
            throw new InvalidDateException("Date must not be null");
        }
        if (date.isBefore(borrowDate)) {
            throw new InvalidDateException("Date " + date + " is before the borrow date " + borrowDate);
        }
    }
}