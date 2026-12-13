package com.dsu.bookapi;

import java.util.List;

public record MeResponse(String username, List<String> authorities) {
}
