package com.arjin.library.model;

public class Magazine extends LibraryItem {

    private static final int LOAN_PERIOD_DAYS = 14;

    public Magazine(String id, String title) {
        super(id, title);
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }
}