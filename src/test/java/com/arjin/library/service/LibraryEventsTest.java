package com.arjin.library.service;

import com.arjin.library.event.LibraryStatistics;
import com.arjin.library.event.LoanEventListener;
import com.arjin.library.exception.InvalidInputException;
import com.arjin.library.exception.ItemNotAvailableException;
import com.arjin.library.fine.DailyFineCalculator;
import com.arjin.library.model.Dvd;
import com.arjin.library.model.Loan;
import com.arjin.library.model.Patron;
import com.arjin.library.policy.StudentPolicy;
import com.arjin.library.repository.InMemoryItemRepository;
import com.arjin.library.repository.InMemoryLoanRepository;
import com.arjin.library.repository.InMemoryPatronRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryEventsTest {

    // A DVD borrowed on 1 December is due on 8 December.
    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 12, 1);
    private static final LocalDate FIVE_DAYS_LATE = LocalDate.of(2026, 12, 13);

    /** Test double: remembers every event instead of doing real work. */
    private static class RecordingListener implements LoanEventListener {
        final List<String> events = new ArrayList<>();

        @Override
        public void onItemBorrowed(Loan loan) {
            events.add("borrowed " + loan.getItem().getId());
        }

        @Override
        public void onItemReturned(Loan loan, BigDecimal fineCharged) {
            events.add("returned " + loan.getItem().getId() + " fine " + fineCharged);
        }

        @Override
        public void onFinePaid(Patron patron, BigDecimal amountPaid) {
            events.add("paid " + patron.getId() + " " + amountPaid);
        }
    }

    private Library library;
    private RecordingListener recorder;

    @BeforeEach
    void setUp() {
        library = new Library(
                new InMemoryItemRepository(),
                new InMemoryPatronRepository(),
                new InMemoryLoanRepository(),
                new DailyFineCalculator());
        library.registerPatron(new Patron("S1", "Ayse", new StudentPolicy()));
        library.addItem(new Dvd("D1", "Inception"));

        recorder = new RecordingListener();
        library.addListener(recorder);
    }

    // ---------- notifications ----------

    @Test
    void borrowingNotifiesListeners() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertEquals(List.of("borrowed D1"), recorder.events);
    }

    @Test
    void returningNotifiesListenersWithTheFine() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.returnItem("D1", FIVE_DAYS_LATE);
        assertEquals(List.of("borrowed D1", "returned D1 fine 5.00"), recorder.events);
    }

    @Test
    void payingAFineNotifiesListeners() {
        library.borrow("S1", "D1", BORROW_DATE);
        library.returnItem("D1", FIVE_DAYS_LATE);
        library.payFine("S1", new BigDecimal("5.00"));
        assertEquals("paid S1 5.00", recorder.events.get(2));
    }

    @Test
    void failedBorrowDoesNotNotifyListeners() {
        library.borrow("S1", "D1", BORROW_DATE);
        assertThrows(ItemNotAvailableException.class, () -> library.borrow("S1", "D1", BORROW_DATE));
        assertEquals(1, recorder.events.size());
    }

    @Test
    void everyRegisteredListenerIsNotified() {
        LibraryStatistics statistics = new LibraryStatistics();
        library.addListener(statistics);

        library.borrow("S1", "D1", BORROW_DATE);

        assertEquals(1, recorder.events.size());
        assertEquals(1, statistics.getBorrowCount());
    }

    // ---------- addListener / removeListener ----------

    @Test
    void removedListenerIsNoLongerNotified() {
        library.removeListener(recorder);
        library.borrow("S1", "D1", BORROW_DATE);
        assertTrue(recorder.events.isEmpty());
    }

    @Test
    void addingNullListenerThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.addListener(null));
    }

    @Test
    void removingNullListenerThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.removeListener(null));
    }
}
