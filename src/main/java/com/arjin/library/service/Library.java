package com.arjin.library.service;

import com.arjin.library.exception.DuplicateItemException;
import com.arjin.library.exception.DuplicatePatronException;
import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.exception.ItemNotFoundException;
import com.arjin.library.exception.PatronNotFoundException;
import com.arjin.library.model.LibraryItem;
import com.arjin.library.model.Patron;
import com.arjin.library.repository.ItemRepository;
import com.arjin.library.repository.LoanRepository;
import com.arjin.library.repository.PatronRepository;

/**
 * Entry point of the system: applies the library rules and coordinates
 * items, patrons and loans. All dependencies are injected through the constructor (DIP).
 */
public class Library {

    private final ItemRepository itemRepository;
    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;

    public Library(ItemRepository itemRepository,
                   PatronRepository patronRepository,
                   LoanRepository loanRepository) {
        if (itemRepository == null || patronRepository == null || loanRepository == null) {
            throw new InvalidInputException("Library dependencies must not be null");
        }
        this.itemRepository = itemRepository;
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
    }

    // ---------- items ----------

    /** Adds a new item to the catalogue. Ids must be unique. */
    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new InvalidInputException("Item must not be null");
        }
        if (itemRepository.existsById(item.getId())) {
            throw new DuplicateItemException(item.getId());
        }
        itemRepository.save(item);
    }

    /** Returns the item with the given id, or throws if there is none. */
    public LibraryItem findItem(String itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
    }

    // ---------- patrons ----------

    /** Registers a new patron. Ids must be unique. */
    public void registerPatron(Patron patron) {
        if (patron == null) {
            throw new InvalidInputException("Patron must not be null");
        }
        if (patronRepository.existsById(patron.getId())) {
            throw new DuplicatePatronException(patron.getId());
        }
        patronRepository.save(patron);
    }

    /** Returns the patron with the given id, or throws if there is none. */
    public Patron findPatron(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException(patronId));
    }
}