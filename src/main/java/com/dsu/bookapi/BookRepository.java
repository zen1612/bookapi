package com.dsu.bookapi;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String keyword);

    List<Book> findByTotalCopiesGreaterThanEqualAndTitleContainingIgnoreCase(int minTotalCopies, String keyword);
}
