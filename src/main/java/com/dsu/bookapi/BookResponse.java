package com.dsu.bookapi;

public record BookResponse(Long id, String title, int totalCopies, int publishedYear) {

    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getTotalCopies(), book.getPublishedYear());
    }
}
