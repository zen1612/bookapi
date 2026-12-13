package com.dsu.bookapi;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LoanServiceTest {

    private BookRepository bookRepository;
    private LoanRepository loanRepository;
    private AppUserRepository userRepository;
    private LoanService service;

    private final Book book = new Book(1L, "Mathematics Textbook", 1, 2022);
    private final AppUser mina = new AppUser("mina", "hash", "USER");
    private final LocalDate returnBy = LocalDate.now().plusDays(7);

    @BeforeEach
    void setUp() {
        bookRepository = mock(BookRepository.class);
        loanRepository = mock(LoanRepository.class);
        userRepository = mock(AppUserRepository.class);
        service = new LoanService(bookRepository, loanRepository, userRepository);
    }

    @Test
    void createRefusesMissingBook() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.create(99L, "mina", returnBy));
        verify(loanRepository, never()).save(any());
    }

    @Test
    void createRefusesWhenAllCopiesAreOnLoan() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.countByBookIdAndReturnedFalse(1L)).thenReturn(1L);

        assertThrows(ConflictException.class, () -> service.create(1L, "omar", returnBy));
        verify(loanRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 31})
    void createRefusesInvalidReturnDate(int days) {
        LocalDate date = LocalDate.now().plusDays(days);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "mina", date));
        assertEquals("returnBy must be within 30 days", error.getMessage());
        verify(loanRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 30})
    void createSavesWithTheLoggedInOwner(int days) {
        LocalDate date = LocalDate.now().plusDays(days);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.countByBookIdAndReturnedFalse(1L)).thenReturn(0L);
        when(userRepository.findByUsername("mina")).thenReturn(Optional.of(mina));
        when(loanRepository.save(any(Loan.class))).thenAnswer(call -> call.getArgument(0));

        Loan loan = service.create(1L, "mina", date);

        assertSame(mina, loan.getOwner());
        assertSame(book, loan.getBook());
        assertEquals(date, loan.getReturnBy());
        assertNotNull(loan.getCreatedAt());
        assertFalse(loan.isReturned());
        verify(loanRepository).save(loan);
    }

    private Loan minasLoan() {
        Loan loan = new Loan(book, mina, returnBy);
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
        return loan;
    }

    @Test
    void deleteRefusesAnotherUser() {
        minasLoan();

        assertThrows(ForbiddenException.class, () -> service.delete(1L, "omar", false));
        verify(loanRepository, never()).delete(any());
    }

    @Test
    void ownerMayDelete() {
        Loan loan = minasLoan();
        service.delete(1L, "mina", false);
        verify(loanRepository).delete(loan);
    }

    @Test
    void adminMayDeleteAnotherUsersLoan() {
        Loan loan = minasLoan();
        service.delete(1L, "admin", true);
        verify(loanRepository).delete(loan);
    }

    @ParameterizedTest
    @ValueSource(strings = {"omar", "admin"})
    void onlyOwnerMayReturnLoan(String username) {
        Loan loan = minasLoan();

        assertThrows(ForbiddenException.class, () -> service.returnBook(1L, username));
        assertFalse(loan.isReturned());
    }

    @Test
    void ownerMayReturnTheOnlyCopy() {
        Loan loan = minasLoan();
        when(loanRepository.countByBookIdAndReturnedFalse(1L)).thenReturn(1L);

        assertSame(loan, service.returnBook(1L, "mina"));
        assertTrue(loan.isReturned());
    }
}
