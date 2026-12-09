package com.arjin.library.repository;

import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.model.Book;
import com.arjin.library.model.Dvd;
import com.arjin.library.model.Loan;
import com.arjin.library.model.Patron;
import com.arjin.library.policy.StudentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryLoanRepositoryTest {

    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 12, 1);

    private LoanRepository repository;
    private Patron ayse;
    private Loan bookLoan;
    private Loan dvdLoan;

    @BeforeEach
    void setUp() {
        repository = new InMemoryLoanRepository();
        ayse = new Patron("P1", "Ayse", new StudentPolicy());
        bookLoan = new Loan(new Book("B1", "Clean Code", "Robert C. Martin"), ayse, BORROW_DATE);
        dvdLoan = new Loan(new Dvd("D1", "Inception"), ayse, BORROW_DATE);
    }

    @Test
    void findActiveLoanByItemIdReturnsTheOpenLoan() {
        repository.save(bookLoan);
        assertEquals(Optional.of(bookLoan), repository.findActiveLoanByItemId("B1"));
    }

    @Test
    void findActiveLoanByItemIdIsEmptyAfterTheItemIsReturned() {
        repository.save(bookLoan);
        bookLoan.markReturned(LocalDate.of(2026, 12, 5));
        assertEquals(Optional.empty(), repository.findActiveLoanByItemId("B1"));
    }

    @Test
    void findActiveLoansByPatronIdSkipsReturnedLoans() {
        repository.save(bookLoan);
        repository.save(dvdLoan);
        bookLoan.markReturned(LocalDate.of(2026, 12, 5));
        assertEquals(List.of(dvdLoan), repository.findActiveLoansByPatronId("P1"));
    }

    @Test
    void findAllByPatronIdIncludesReturnedLoans() {
        repository.save(bookLoan);
        repository.save(dvdLoan);
        bookLoan.markReturned(LocalDate.of(2026, 12, 5));
        assertEquals(List.of(bookLoan, dvdLoan), repository.findAllByPatronId("P1"));
    }

    @Test
    void savingTheSameLoanTwiceStoresItOnce() {
        repository.save(bookLoan);
        repository.save(bookLoan);
        assertEquals(1, repository.findAllByPatronId("P1").size());
    }

    @Test
    void savingNullLoanThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> repository.save(null));
    }
}