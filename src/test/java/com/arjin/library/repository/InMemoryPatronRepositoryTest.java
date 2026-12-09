package com.arjin.library.repository;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.Patron;
import com.arjin.library.policy.FacultyPolicy;
import com.arjin.library.policy.StudentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryPatronRepositoryTest {

    private PatronRepository repository;
    private Patron ayse;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPatronRepository();
        ayse = new Patron("P1", "Ayse", new StudentPolicy());
    }

    @Test
    void savedPatronCanBeFoundById() {
        repository.save(ayse);
        assertEquals(Optional.of(ayse), repository.findById("P1"));
    }

    @Test
    void findByIdReturnsEmptyForUnknownPatron() {
        assertEquals(Optional.empty(), repository.findById("NOPE"));
    }

    @Test
    void existsByIdIsTrueOnlyAfterSaving() {
        assertFalse(repository.existsById("P1"));
        repository.save(ayse);
        assertTrue(repository.existsById("P1"));
    }

    @Test
    void findAllReturnsPatronsInTheOrderTheyWereSaved() {
        Patron mehmet = new Patron("P2", "Mehmet", new FacultyPolicy());
        repository.save(ayse);
        repository.save(mehmet);
        assertEquals(List.of(ayse, mehmet), repository.findAll());
    }

    @Test
    void savingNullPatronThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> repository.save(null));
    }
}