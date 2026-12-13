package com.dsu.bookapi;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record LoanUpdateRequest(
        @NotNull(message = "returned is required") Boolean returned,
        LocalDate returnBy) {
}
