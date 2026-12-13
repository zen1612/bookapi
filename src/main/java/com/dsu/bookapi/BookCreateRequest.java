package com.dsu.bookapi;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(
        @NotBlank(message = " is required")
        @Size(max = 100, message = "title must be at most 100 characters")
        String title,

        @Min(value = 1, message = "totalCopies must be greater than zero")
        int totalCopies,

        int publishedYear){
}
