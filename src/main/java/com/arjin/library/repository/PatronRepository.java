package com.arjin.library.repository;

import com.arjin.library.model.Patron;

import java.util.List;
import java.util.Optional;

/** Stores registered patrons. */
public interface PatronRepository {

    void save(Patron patron);

    Optional<Patron> findById(String id);

    boolean existsById(String id);

    List<Patron> findAll();
}