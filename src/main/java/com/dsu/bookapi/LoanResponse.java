package com.dsu.bookapi;

import java.time.LocalDateTime;

// What the API sends back. Not the entity: no Hibernate proxy, no password hash, and the shape is our choice.
// Week 11: "owner" is the account's username (was reservedBy).
public record LoanResponse(Long id, Long bookId, String bookTitle,
                                  String owner, LocalDateTime startTime, LocalDateTime endTime) {

    public static LoanResponse from(Loan l) {
        return new LoanResponse(
                l.getId(),
                l.getRoom().getId(),
                l.getRoom().getTitle(),          // this line may load the Book
                l.getOwner().getUsername(),     // and this one the AppUser, unless fetched with a JOIN
                l.getStartTime(),
                l.getEndTime());
    }
}
