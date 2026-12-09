package com.arjin.library.repository;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.Loan;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Keeps every loan in memory. Searches use streams (week 5). */
public class InMemoryLoanRepository implements LoanRepository {

    private final List<Loan> loans = new ArrayList<>();

    @Override
    public void save(Loan loan) {
        if (loan == null) {
            throw new InvalidInputException("Loan must not be null");
        }
        if (!loans.contains(loan)) {
            loans.add(loan);
        }
    }

    @Override
    public Optional<Loan> findActiveLoanByItemId(String itemId) {
        return loans.stream()
                .filter(Loan::isActive)
                .filter(loan -> loan.getItem().getId().equals(itemId))
                .findFirst();
    }

    @Override
    public List<Loan> findActiveLoansByPatronId(String patronId) {
        return loans.stream()
                .filter(Loan::isActive)
                .filter(loan -> loan.getPatron().getId().equals(patronId))
                .toList();
    }

    @Override
    public List<Loan> findAllByPatronId(String patronId) {
        return loans.stream()
                .filter(loan -> loan.getPatron().getId().equals(patronId))
                .toList();
    }
}