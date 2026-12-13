package com.dsu.bookapi;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    boolean existsByBookId(Long bookId);

    @Query("""
            select l from Loan l
            join fetch l.book
            join fetch l.owner
            where l.book.id = :bookId
            order by l.createdAt
            """)
    List<Loan> findByBookWithOwner(@Param("bookId") Long bookId);

    @Query("""
            select l from Loan l
            join fetch l.book
            join fetch l.owner
            where l.owner.username = :username
            order by l.createdAt
            """)
    List<Loan> findMine(@Param("username") String username);

    long countByBookIdAndReturnedFalse(Long bookId);
}