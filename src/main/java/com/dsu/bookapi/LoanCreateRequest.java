package com.dsu.bookapi;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record LoanCreateRequest(
        @NotNull(message = "returnBy is required")
        LocalDate returnBy) {
}