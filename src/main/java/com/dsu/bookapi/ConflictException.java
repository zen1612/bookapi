package com.dsu.bookapi;

// Thrown by a service when a request is valid but clashes with data that exists. The controller answers 409.
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
