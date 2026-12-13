package com.dsu.bookapi;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/books/{bookId}/loans")
    public List<LoanResponse> listForBook(@PathVariable Long bookId) {
        return loanService.findByBook(bookId).stream()
                .map(LoanResponse::from)
                .toList();
    }

    @PostMapping("/books/{bookId}/loans")
    public ResponseEntity<LoanResponse> create(@PathVariable Long bookId,
                                               @Valid @RequestBody LoanCreateRequest request,
                                               Authentication authentication) {
        Loan l = loanService.create(bookId, authentication.getName(),
                request.returnBy());
        return ResponseEntity
                .created(URI.create("/api/loans/" + l.getId()))
                .body(LoanResponse.from(l));
    }

    @GetMapping("/loans/mine")
    public List<LoanResponse> mine(Authentication authentication) {
        return loanService.findMine(authentication.getName()).stream()
                .map(LoanResponse::from)
                .toList();
    }

    @GetMapping("/loans/{id}")
    public LoanResponse findOne(@PathVariable Long id, Authentication authentication) {
        return LoanResponse.from(
                loanService.get(id, authentication.getName(), isAdmin(authentication)));
    }

    @PutMapping("/loans/{id}")
    public LoanResponse update(@PathVariable Long id,
                               @Valid @RequestBody(required = false) LoanUpdateRequest request,
                               Authentication authentication) {
        String username = authentication.getName();
        // Existing clients send an empty PUT to return a book.
        if (request == null) {
            return LoanResponse.from(loanService.returnBook(id, username));
        }
        return LoanResponse.from(loanService.update(id, username, request.returned(), request.returnBy()));
    }

    @DeleteMapping("/loans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id, Authentication authentication) {
        loanService.delete(id, authentication.getName(), isAdmin(authentication));
    }

    private static boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
