package com.arjin.library.service;

import com.arjin.library.exception.DuplicateItemException;
import com.arjin.library.exception.DuplicatePatronException;
import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.exception.ItemNotFoundException;
import com.arjin.library.exception.PatronNotFoundException;
import com.arjin.library.fine.DailyFineCalculator;
import com.arjin.library.model.Book;
import com.arjin.library.model.Dvd;
import com.arjin.library.model.Patron;
import com.arjin.library.policy.StudentPolicy;
import com.arjin.library.repository.InMemoryItemRepository;
import com.arjin.library.repository.InMemoryLoanRepository;
import com.arjin.library.repository.InMemoryPatronRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LibraryTest {

    private Library library;
    private Book book;
    private Patron ayse;

    @BeforeEach
    void setUp() {
        library = new Library(
                new InMemoryItemRepository(),
                new InMemoryPatronRepository(),
                new InMemoryLoanRepository(),
                new DailyFineCalculator());
        book = new Book("B1", "Clean Code", "Robert C. Martin");
        ayse = new Patron("P1", "Ayse", new StudentPolicy());
    }

    // ---------- construction ----------

    @Test
    void creatingLibraryWithMissingRepositoryThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> new Library(null, new InMemoryPatronRepository(),
                        new InMemoryLoanRepository(), new DailyFineCalculator()));
    }

    @Test
    void creatingLibraryWithoutFineCalculatorThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> new Library(new InMemoryItemRepository(), new InMemoryPatronRepository(),
                        new InMemoryLoanRepository(), null));
    }

    // ---------- addItem / findItem ----------

    @Test
    void addedItemCanBeFoundById() {
        library.addItem(book);
        assertEquals(book, library.findItem("B1"));
    }

    @Test
    void addingItemWithExistingIdThrowsDuplicateItemException() {
        library.addItem(book);
        assertThrows(DuplicateItemException.class, () -> library.addItem(new Dvd("B1", "Inception")));
    }

    @Test
    void addingNullItemThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.addItem(null));
    }

    @Test
    void findingUnknownItemThrowsItemNotFoundException() {
        assertThrows(ItemNotFoundException.class, () -> library.findItem("NOPE"));
    }

    // ---------- registerPatron / findPatron ----------

    @Test
    void registeredPatronCanBeFoundById() {
        library.registerPatron(ayse);
        assertEquals(ayse, library.findPatron("P1"));
    }

    @Test
    void registeringPatronWithExistingIdThrowsDuplicatePatronException() {
        library.registerPatron(ayse);
        assertThrows(DuplicatePatronException.class,
                () -> library.registerPatron(new Patron("P1", "Mehmet", new StudentPolicy())));
    }

    @Test
    void registeringNullPatronThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.registerPatron(null));
    }

    @Test
    void findingUnknownPatronThrowsPatronNotFoundException() {
        assertThrows(PatronNotFoundException.class, () -> library.findPatron("NOPE"));
    }
}