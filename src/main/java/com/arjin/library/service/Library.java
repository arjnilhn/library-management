package com.arjin.library.service;

import com.arjin.library.exception.*;
import com.arjin.library.fine.FineCalculator;
import com.arjin.library.model.LibraryItem;
import com.arjin.library.model.Loan;
import com.arjin.library.model.Patron;
import com.arjin.library.repository.ItemRepository;
import com.arjin.library.repository.LoanRepository;
import com.arjin.library.repository.PatronRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Entry point of the system: applies the library rules and coordinates
 * items, patrons and loans. All dependencies are injected through the constructor (DIP).
 */
public class Library {

    private final ItemRepository itemRepository;
    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;
    private final FineCalculator fineCalculator;

    public Library(ItemRepository itemRepository,
                   PatronRepository patronRepository,
                   LoanRepository loanRepository,
                   FineCalculator fineCalculator) {
        if (itemRepository == null || patronRepository == null
                || loanRepository == null || fineCalculator == null) {
            throw new InvalidInputException("Library dependencies must not be null");
        }
        this.itemRepository = itemRepository;
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
        this.fineCalculator = fineCalculator;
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

    // ---------- borrowing ----------

    /** True if the item exists and nobody has it on loan right now. */
    public boolean isAvailable(String itemId) {
        findItem(itemId);
        return loanRepository.findActiveLoanByItemId(itemId).isEmpty();
    }

    /**
     * Lends the item to the patron on the given date.
     * The due date depends on the item type, the limit depends on the patron type.
     */
    public Loan borrow(String patronId, String itemId, LocalDate borrowDate) {
        if (borrowDate == null) {
            throw new InvalidDateException("Borrow date must not be null");
        }
        Patron patron = findPatron(patronId);
        LibraryItem item = findItem(itemId);

        if (loanRepository.findActiveLoanByItemId(itemId).isPresent()) {
            throw new ItemNotAvailableException(itemId);
        }
        if (patron.hasUnpaidFines()) {
            throw new UnpaidFinesException(patronId, patron.getFineBalance());
        }
        int activeLoanCount = loanRepository.findActiveLoansByPatronId(patronId).size();
        if (!patron.getPolicy().allowsAnotherLoan(activeLoanCount)) {
            throw new BorrowingLimitExceededException(patronId, patron.getPolicy().getBorrowingLimit());
        }

        Loan loan = new Loan(item, patron, borrowDate);
        loanRepository.save(loan);
        return loan;
    }

    /** Loans of the patron that are not returned yet. */
    public List<Loan> getActiveLoans(String patronId) {
        findPatron(patronId);
        return loanRepository.findActiveLoansByPatronId(patronId);
    }

    // ---------- returning ----------

    /**
     * Takes the item back on the given date. If it is late, the fine is
     * added to the patron's balance. Returns the fine that was charged (0.00 if on time).
     */
    public BigDecimal returnItem(String itemId, LocalDate returnDate) {
        if (returnDate == null) {
            throw new InvalidDateException("Return date must not be null");
        }
        findItem(itemId);
        Loan loan = loanRepository.findActiveLoanByItemId(itemId)
                .orElseThrow(() -> new ItemNotOnLoanException(itemId));

        loan.markReturned(returnDate);
        BigDecimal fine = fineCalculator.calculateFine(loan, returnDate);
        loan.getPatron().addFine(fine);
        return fine;
    }

    // ---------- fines ----------

    /** The fine the item would cost if it were returned on the given date. */
    public BigDecimal calculateFine(String itemId, LocalDate onDate) {
        findItem(itemId);
        Loan loan = loanRepository.findActiveLoanByItemId(itemId)
                .orElseThrow(() -> new ItemNotOnLoanException(itemId));
        return fineCalculator.calculateFine(loan, onDate);
    }

    /** Pays part or all of the patron's fines. Returns what is still owed. */
    public BigDecimal payFine(String patronId, BigDecimal amount) {
        Patron patron = findPatron(patronId);
        patron.payFine(amount);
        return patron.getFineBalance();
    }
}
