package com.dsu.bookapi;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final AppUserRepository userRepository;

    public LoanService(BookRepository bookRepository, LoanRepository loanRepository,
                       AppUserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
    }

    public List<Loan> findByBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new NotFoundException("book " + bookId + " not found");
        }
        return loanRepository.findByBookWithOwner(bookId);
    }

    public List<Loan> findMine(String username) {
        return loanRepository.findMine(username);
    }

    @Transactional(readOnly = true)
    public Loan get(Long id, String username, boolean admin) {
        Loan l = find(id);
        requireOwnerOrAdmin(l, username, admin);
        return l;
    }

    @Transactional
    public Loan create(Long bookId, String username, LocalDate returnBy) {
        checkReturnBy(returnBy);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("book " + bookId + " not found"));

        checkAvailability(book);

        AppUser owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("account " + username + " not found"));

        return loanRepository.save(new Loan(book, owner, returnBy));
    }

    private void checkAvailability(Book book) {
        long copiesOnLoan = loanRepository.countByBookIdAndReturnedFalse(book.getId());
        if (copiesOnLoan >= book.getTotalCopies()) {
            throw new ConflictException("No copies available");
        }
    }

    private void checkReturnBy(LocalDate returnBy) {
        LocalDate today = LocalDate.now();

        if (returnBy == null || !returnBy.isAfter(today)
                || returnBy.isAfter(today.plusDays(30))) {
            throw new IllegalArgumentException("returnBy must be within 30 days");
        }
    }

    @Transactional
    public Loan returnBook(Long id, String username) {
        return update(id, username, true, null);
    }

    @Transactional
    public Loan update(Long id, String username, boolean returned, LocalDate returnBy) {
        Loan loan = find(id);
        requireOwner(loan, username);

        LocalDate dueDate = returnBy == null ? loan.getReturnBy() : returnBy;

        // A late book can still be returned without changing its due date.
        if (returnBy != null || !returned) {
            checkReturnBy(dueDate);
        }

        // Only reopening a returned loan consumes an additional copy.
        if (loan.isReturned() && !returned) {
            checkAvailability(loan.getBook());
        }

        loan.update(returned, dueDate);
        return loan;
    }

    @Transactional
    public void delete(Long id, String username, boolean admin) {
        Loan l = find(id);
        requireOwnerOrAdmin(l, username, admin);
        loanRepository.delete(l);
    }

    private Loan find(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("loan " + id + " not found"));
    }

    private void requireOwner(Loan l, String username) {
        if (!l.isOwnedBy(username)) {
            throw new ForbiddenException("loan " + l.getId() + " belongs to another user");
        }
    }

    private void requireOwnerOrAdmin(Loan l, String username, boolean admin) {
        if (!admin) {
            requireOwner(l, username);
        }
    }
}
