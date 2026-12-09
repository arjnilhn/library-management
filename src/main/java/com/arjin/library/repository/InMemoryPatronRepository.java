package com.arjin.library.repository;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.Patron;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps patrons in memory, in the order they were registered. */
public class InMemoryPatronRepository implements PatronRepository {

    private final Map<String, Patron> patrons = new LinkedHashMap<>();

    @Override
    public void save(Patron patron) {
        if (patron == null) {
            throw new InvalidInputException("Patron must not be null");
        }
        patrons.put(patron.getId(), patron);
    }

    @Override
    public Optional<Patron> findById(String id) {
        return Optional.ofNullable(patrons.get(id));
    }

    @Override
    public boolean existsById(String id) {
        return patrons.containsKey(id);
    }

    @Override
    public List<Patron> findAll() {
        return List.copyOf(patrons.values());
    }
}