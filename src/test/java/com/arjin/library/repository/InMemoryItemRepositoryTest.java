package com.arjin.library.repository;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.Book;
import com.arjin.library.model.Dvd;
import com.arjin.library.model.LibraryItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryItemRepositoryTest {

    private ItemRepository repository;
    private LibraryItem book;

    @BeforeEach
    void setUp() {
        repository = new InMemoryItemRepository();
        book = new Book("B1", "Clean Code", "Robert C. Martin");
    }

    @Test
    void savedItemCanBeFoundById() {
        repository.save(book);
        assertEquals(Optional.of(book), repository.findById("B1"));
    }

    @Test
    void findByIdReturnsEmptyForUnknownItem() {
        assertEquals(Optional.empty(), repository.findById("NOPE"));
    }

    @Test
    void existsByIdIsTrueOnlyAfterSaving() {
        assertFalse(repository.existsById("B1"));
        repository.save(book);
        assertTrue(repository.existsById("B1"));
    }

    @Test
    void findAllReturnsItemsInTheOrderTheyWereSaved() {
        LibraryItem dvd = new Dvd("D1", "Inception");
        repository.save(book);
        repository.save(dvd);
        assertEquals(List.of(book, dvd), repository.findAll());
    }

    @Test
    void savingNullItemThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> repository.save(null));
    }
}