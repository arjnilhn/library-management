package com.arjin.library.model;

import com.arjin.library.exception.InvalidInputException;

public class Book extends LibraryItem {

    private static final int LOAN_PERIOD_DAYS = 21;

    private final String author;

    public Book(String id, String title, String author) {
        super(id, title);
        if (author == null || author.isBlank()) {
            throw new InvalidInputException("Book author must not be blank");
        }
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }
}