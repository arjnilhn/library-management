package com.arjin.library.repository;

import com.arjin.library.model.LibraryItem;

import java.util.List;
import java.util.Optional;

/** Stores library items. The Library depends on this interface, not on a concrete storage. */
public interface ItemRepository {

    void save(LibraryItem item);

    Optional<LibraryItem> findById(String id);

    boolean existsById(String id);

    List<LibraryItem> findAll();
}