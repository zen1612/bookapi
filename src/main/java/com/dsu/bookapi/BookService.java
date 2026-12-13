package com.dsu.bookapi;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public BookService(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    public List<Book> search(Integer minCopies, String keyword) {
        if (minCopies == null) {
            return bookRepository.findByTitleContainingIgnoreCase(keyword);
        }
        return bookRepository
                .findByTotalCopiesGreaterThanEqualAndNameContainingIgnoreCase(minCopies, keyword);
    }

    public Book get(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("book " + id + " not found"));
    }

    public Book create(String title, int totalCopies, int publishedYear) {
        return bookRepository.save(new Book(null, title, totalCopies, publishedYear));
    }

    @Transactional
    public Book update(Long id, String title, int totalCopies, int publishedYear) {
        Book book = get(id);
        book.update(title, totalCopies, publishedYear);
        return book;
    }

    @Transactional
    public void delete(Long id) {
        Book book = get(id);
        if (loanRepository.existsByRoomId(id)) {
            throw new ConflictException("book " + id + " has reservations");
        }
        bookRepository.delete(book);
    }

    public int count() {
        return (int) bookRepository.count();
    }
}
