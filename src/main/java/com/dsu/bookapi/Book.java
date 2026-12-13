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

    private String name;

    private int totalCopies;

    private int publishedYear;

    protected Book() { }

    public Book(Long id, String name, int totalCopies, int publishedYear) {
        this.id = id;
        this.name = name;
        this.totalCopies = totalCopies;
        this.publishedYear = publishedYear;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return totalCopies;
    }

    public void update(String name, int totalCopies) {
        this.name = name;
        this.totalCopies = totalCopies;
    }
}
