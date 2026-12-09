package com.arjin.library.repository;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.LibraryItem;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps items in memory, in the order they were added. */
public class InMemoryItemRepository implements ItemRepository {

    private final Map<String, LibraryItem> items = new LinkedHashMap<>();

    @Override
    public void save(LibraryItem item) {
        if (item == null) {
            throw new InvalidInputException("Item must not be null");
        }
        items.put(item.getId(), item);
    }

    @Override
    public Optional<LibraryItem> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public boolean existsById(String id) {
        return items.containsKey(id);
    }

    @Override
    public List<LibraryItem> findAll() {
        return List.copyOf(items.values());
    }
}