# Library Management System

Advanced Object-Oriented Programming – Final Project (Topic 3: Library Management)

A small library lending system written in **Java 17**. There is no `main` method and no user interface:
the domain classes are exercised only through **JUnit 5** unit tests, as the project brief requires.

## Features

| Operation | Method |
|---|---|
| Add an item (book, DVD, magazine) | `Library.addItem` |
| Register a patron (student, faculty) | `Library.registerPatron` |
| Borrow an item | `Library.borrow` |
| Return an item (fine is charged automatically) | `Library.returnItem` |
| Calculate the current overdue fine | `Library.calculateFine` |
| Pay a fine | `Library.payFine` |

### Rules

| Item type | Loan period |
|---|---|
| Book | 21 days |
| Magazine | 14 days |
| DVD | 7 days |

| Patron type | Borrowing limit | Daily fine |
|---|---|---|
| Student | 3 items | 1.00 TL |
| Faculty | 10 items | 0.50 TL |

- A patron with unpaid fines cannot borrow.
- An item can be on loan to only one patron at a time.
- Every method that depends on a date takes the date as a parameter; the system clock is never read.

## Design

| Pattern / principle | Where |
|---|---|
| **Strategy** | `PatronPolicy` (Student / Faculty rules), `FineCalculator` (how a fine is computed) |
| **Decorator** | `CappedFineCalculator` wraps any `FineCalculator` and limits the maximum fine |
| **Observer** | `LoanEventListener` is notified on borrow, return and payment; `LibraryStatistics` is one listener |
| **Repository + Dependency Injection** | `Library` receives `ItemRepository`, `PatronRepository`, `LoanRepository` and `FineCalculator` through its constructor |
| **Polymorphism (OCP)** | each `LibraryItem` subtype decides its own loan period, no `if/else` on the type |

### Class diagram

```mermaid
classDiagram
    direction TB

    class Library {
        -List~LoanEventListener~ listeners
        +Library(ItemRepository, PatronRepository, LoanRepository, FineCalculator)
        +addListener(LoanEventListener) void
        +removeListener(LoanEventListener) void
        +addItem(LibraryItem) void
        +findItem(String) LibraryItem
        +registerPatron(Patron) void
        +findPatron(String) Patron
        +isAvailable(String) boolean
        +borrow(String patronId, String itemId, LocalDate) Loan
        +getActiveLoans(String) List~Loan~
        +returnItem(String itemId, LocalDate) BigDecimal
        +calculateFine(String itemId, LocalDate) BigDecimal
        +payFine(String patronId, BigDecimal) BigDecimal
    }

    class LibraryItem {
        <<abstract>>
        -String id
        -String title
        +getLoanPeriodDays()* int
        +calculateDueDate(LocalDate) LocalDate
    }
    class Book {
        -String author
        +getLoanPeriodDays() int
    }
    class Dvd {
        +getLoanPeriodDays() int
    }
    class Magazine {
        +getLoanPeriodDays() int
    }

    class Patron {
        -String id
        -String name
        -BigDecimal fineBalance
        +changePolicy(PatronPolicy) void
        +hasUnpaidFines() boolean
        +addFine(BigDecimal) void
        +payFine(BigDecimal) void
    }

    class PatronPolicy {
        <<interface>>
        +getBorrowingLimit() int
        +getDailyFine() BigDecimal
        +allowsAnotherLoan(int) boolean
    }
    class StudentPolicy {
        limit 3, 1.00 TL per day
    }
    class FacultyPolicy {
        limit 10, 0.50 TL per day
    }

    class Loan {
        -LocalDate borrowDate
        -LocalDate dueDate
        -LocalDate returnDate
        +isActive() boolean
        +markReturned(LocalDate) void
        +daysOverdue(LocalDate) long
        +isOverdue(LocalDate) boolean
        +getReturnDate() Optional~LocalDate~
    }

    class FineCalculator {
        <<interface>>
        +calculateFine(Loan, LocalDate) BigDecimal
    }
    class DailyFineCalculator
    class CappedFineCalculator {
        -BigDecimal maxFine
    }

    class LoanEventListener {
        <<interface>>
        +onItemBorrowed(Loan) void
        +onItemReturned(Loan, BigDecimal) void
        +onFinePaid(Patron, BigDecimal) void
    }
    class LibraryStatistics {
        -int borrowCount
        -int returnCount
        -BigDecimal totalFinesCharged
        -BigDecimal totalFinesPaid
        +getOutstandingFines() BigDecimal
    }

    class ItemRepository {
        <<interface>>
    }
    class PatronRepository {
        <<interface>>
    }
    class LoanRepository {
        <<interface>>
        +findActiveLoanByItemId(String) Optional~Loan~
        +findActiveLoansByPatronId(String) List~Loan~
    }
    class InMemoryItemRepository
    class InMemoryPatronRepository
    class InMemoryLoanRepository

    LibraryItem <|-- Book
    LibraryItem <|-- Dvd
    LibraryItem <|-- Magazine

    PatronPolicy <|.. StudentPolicy
    PatronPolicy <|.. FacultyPolicy
    Patron --> "1" PatronPolicy : policy

    Loan --> "1" LibraryItem : item
    Loan --> "1" Patron : patron

    FineCalculator <|.. DailyFineCalculator
    FineCalculator <|.. CappedFineCalculator
    CappedFineCalculator o--> "1" FineCalculator : wraps

    LoanEventListener <|.. LibraryStatistics

    ItemRepository <|.. InMemoryItemRepository
    PatronRepository <|.. InMemoryPatronRepository
    LoanRepository <|.. InMemoryLoanRepository

    Library --> "1" ItemRepository
    Library --> "1" PatronRepository
    Library --> "1" LoanRepository
    Library --> "1" FineCalculator
    Library --> "0..*" LoanEventListener : notifies
    Library ..> Loan : creates
```

### Exception hierarchy

All exceptions are **unchecked** and extend the abstract `LibraryException`.

```mermaid
classDiagram
    direction TB
    class RuntimeException
    class LibraryException {
        <<abstract>>
    }
    RuntimeException <|-- LibraryException
    LibraryException <|-- ItemNotFoundException
    LibraryException <|-- PatronNotFoundException
    LibraryException <|-- DuplicateItemException
    LibraryException <|-- DuplicatePatronException
    LibraryException <|-- ItemNotAvailableException
    LibraryException <|-- BorrowingLimitExceededException
    LibraryException <|-- UnpaidFinesException
    LibraryException <|-- ItemNotOnLoanException
    LibraryException <|-- InvalidPaymentException
    LibraryException <|-- InvalidDateException
    LibraryException <|-- InvalidInputException
```

PNG versions of both diagrams are in [`docs/`](docs).

## Project structure

```
src/main/java/com/arjin/library
 ├── event        LoanEventListener, LibraryStatistics
 ├── exception    LibraryException and its 11 subclasses
 ├── fine         FineCalculator, DailyFineCalculator, CappedFineCalculator
 ├── model        LibraryItem, Book, Dvd, Magazine, Patron, Loan
 ├── policy       PatronPolicy, StudentPolicy, FacultyPolicy
 ├── repository   Item/Patron/Loan repositories and in-memory implementations
 └── service      Library
src/test/java/com/arjin/library   one test class per area (131 tests)
```

## Running the tests

- **IntelliJ IDEA:** right-click `src/test/java` → *Run 'All Tests'*
- **Maven:** `mvn test`
