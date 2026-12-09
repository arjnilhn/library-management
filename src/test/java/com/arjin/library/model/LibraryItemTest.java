package com.arjin.library.model;

import com.arjin.library.exception.InvalidDateException;
import com.arjin.library.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LibraryItemTest {

    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 12, 1);

    // ---------- loan periods (one per item type) ----------

    @Test
    void bookHasTwentyOneDayLoanPeriod() {
        Book book = new Book("B1", "Clean Code", "Robert C. Martin");
        assertEquals(21, book.getLoanPeriodDays());
    }

    @Test
    void dvdHasSevenDayLoanPeriod() {
        Dvd dvd = new Dvd("D1", "Inception");
        assertEquals(7, dvd.getLoanPeriodDays());
    }

    @Test
    void magazineHasFourteenDayLoanPeriod() {
        Magazine magazine = new Magazine("M1", "National Geographic");
        assertEquals(14, magazine.getLoanPeriodDays());
    }

    // ---------- due date calculation ----------

    @Test
    void calculateDueDateAddsBookLoanPeriodToBorrowDate() {
        Book book = new Book("B1", "Clean Code", "Robert C. Martin");
        assertEquals(LocalDate.of(2026, 12, 22), book.calculateDueDate(BORROW_DATE));
    }

    @Test
    void calculateDueDateAddsDvdLoanPeriodToBorrowDate() {
        Dvd dvd = new Dvd("D1", "Inception");
        assertEquals(LocalDate.of(2026, 12, 8), dvd.calculateDueDate(BORROW_DATE));
    }

    @Test
    void calculateDueDateWorksAcrossMonthEnd() {
        Magazine magazine = new Magazine("M1", "National Geographic");
        assertEquals(LocalDate.of(2027, 1, 7), magazine.calculateDueDate(LocalDate.of(2026, 12, 24)));
    }

    @Test
    void calculateDueDateThrowsWhenBorrowDateIsNull() {
        Dvd dvd = new Dvd("D1", "Inception");
        assertThrows(InvalidDateException.class, () -> dvd.calculateDueDate(null));
    }

    // ---------- invalid construction ----------

    @Test
    void creatingItemWithBlankIdThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Dvd("  ", "Inception"));
    }

    @Test
    void creatingItemWithNullTitleThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Magazine("M1", null));
    }

    @Test
    void creatingBookWithBlankAuthorThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Book("B1", "Clean Code", ""));
    }
}