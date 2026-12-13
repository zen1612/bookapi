package com.dsu.bookapi;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatsController {

    private final BookService BookService;

    public StatsController(BookService BookService) {
        this.BookService = BookService;
    }

    @GetMapping("/api/stats")
    public Map<String, Integer> stats() {
        return Map.of("books", BookService.count());
    }
}
