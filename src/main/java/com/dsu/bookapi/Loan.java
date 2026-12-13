package com.dsu.bookapi;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    private LocalDateTime createdAt;
    private LocalDate returnBy;
    private boolean returned;

    protected Loan() { }

    public Loan(Book book, AppUser owner, LocalDate returnBy) {
        this.book = book;
        this.owner = owner;
        this.createdAt = LocalDateTime.now();
        this.returnBy = returnBy;
        this.returned = false;
    }

    public boolean isOwnedBy(String username) {
        return owner.getUsername().equals(username);
    }

    public void updateReturnBy(LocalDate returnBy) {
        this.returnBy = returnBy;
    }

    public void markReturned() {
        this.returned = true;
    }

    public Long getId() { return id; }

    public Book getBook() { return book; }

    public AppUser getOwner() { return owner; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDate getReturnBy() { return returnBy; }

    public boolean isReturned() { return returned; }
}