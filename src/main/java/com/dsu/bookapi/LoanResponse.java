package com.dsu.bookapi;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoanResponse(Long id, Long bookId, String bookTitle,
                           String owner, LocalDateTime createdAt,
                           LocalDate returnBy, boolean returned) {

    public static LoanResponse from(Loan l) {
        return new LoanResponse(
                l.getId(),
                l.getBook().getId(),
                l.getBook().getTitle(),
                l.getOwner().getUsername(),
                l.getCreatedAt(),
                l.getReturnBy(),
                l.isReturned());
    }
}