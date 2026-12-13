package com.dsu.bookapi;

import jakarta.validation.constraints.NotNull;

public record LoanUpdateRequest(
        @NotNull(message = "returned is required")
        Boolean returned
) {}