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

    public List<Book> search(Integer minTotalCopies, String keyword) {
        if (minTotalCopies == null) {
            return bookRepository.findByTitleContainingIgnoreCase(keyword);
        }
        if (minTotalCopies < 1) {
            throw new IllegalArgumentException("minTotalCopies must be greater than 0");
        }
        return bookRepository
                .findByTotalCopiesGreaterThanEqualAndTitleContainingIgnoreCase(minTotalCopies, keyword);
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
        if (loanRepository.existsByBookId(id)) {
            throw new ConflictException("book " + id + " has loans");
        }
        bookRepository.delete(book);
    }

    public int count() {
        return (int) bookRepository.count();
    }
}
