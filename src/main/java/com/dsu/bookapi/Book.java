package com.dsu.bookapi;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private int totalCopies;

    private int publishedYear;

    protected Book() { }

    public Book(Long id, String title, int totalCopies, int publishedYear) {
        this.id = id;
        this.title = title;
        this.totalCopies = totalCopies;
        this.publishedYear = publishedYear;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getPublishedYear() { return publishedYear; }

    public void update(String title, int totalCopies, int publishedYear) {
        this.title = title;
        this.totalCopies = totalCopies;
        this.publishedYear = publishedYear;
    }
}
