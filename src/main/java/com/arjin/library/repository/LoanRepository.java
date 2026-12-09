package com.arjin.library.repository;

import com.arjin.library.model.Loan;

import java.util.List;
import java.util.Optional;

/** Stores loans, both active and returned. */
public interface LoanRepository {

    void save(Loan loan);

    /** The loan that currently holds the item, if the item is out. */
    Optional<Loan> findActiveLoanByItemId(String itemId);

    /** All loans of the patron that are not returned yet. */
    List<Loan> findActiveLoansByPatronId(String patronId);

    /** Full history of the patron, active and returned. */
    List<Loan> findAllByPatronId(String patronId);
}