package com.dsu.bookapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiFailureTest {

    @Autowired
    private MockMvc mvc;

    private static final String BOOK = """
            {"title":"Test Book","totalCopies":2,"publishedYear":2024}
            """;

    private static String basic(String username) {
        String pair = username + ":" + username + "1234";
        return "Basic " + Base64.getEncoder().encodeToString(pair.getBytes(StandardCharsets.UTF_8));
    }

    private ResultActions borrow(int bookId, int days) throws Exception {
        return mvc.perform(post("/api/books/{id}/loans", bookId)
                .header("Authorization", basic("omar"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"returnBy":"%s"}
                        """.formatted(LocalDate.now().plusDays(days))));
    }

    private void expectError(ResultActions result, int code, String message) throws Exception {
        result.andExpect(status().is(code))
                .andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.message").value(message));
    }

    @Test
    void noCopyAvailableIs409() throws Exception {
        expectError(borrow(1, 7), 409, "No copies available");
    }

    @Test
    void returnByAfterThirtyDaysIs400() throws Exception {
        expectError(borrow(2, 31), 400, "returnBy must be within 30 days");
    }

    @Test
    void anotherUsersLoanIs403() throws Exception {
        expectError(mvc.perform(get("/api/loans/1")
                .header("Authorization", basic("omar"))), 403, "loan 1 belongs to another user");
    }

    @Test
    void anotherUserCannotReturnMinasLoan() throws Exception {
        expectError(mvc.perform(put("/api/loans/1")
                .header("Authorization", basic("omar"))), 403, "loan 1 belongs to another user");
    }

    @Test
    void userCreatingBookIs403() throws Exception {
        expectError(mvc.perform(post("/api/books")
                .header("Authorization", basic("mina"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(BOOK)), 403, "admin role required");
    }

    @Test
    void noLoginIs401() throws Exception {
        expectError(mvc.perform(delete("/api/books/1")), 401, "login required");
    }

    @Test
    void deleteBookWithLoansIs409() throws Exception {
        expectError(mvc.perform(delete("/api/books/1")
                .header("Authorization", basic("admin"))), 409, "book 1 has loans");
    }

    @Test
    void missingReturnByIs400() throws Exception {
        ResultActions result = mvc.perform(post("/api/books/2/loans")
                .header("Authorization", basic("mina"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"));

        expectError(result, 400, "request has invalid fields");
        result.andExpect(jsonPath("$.fieldErrors[0].field").value("returnBy"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("returnBy is required"));
    }

    @Test
    void missingLoanIs404() throws Exception {
        expectError(mvc.perform(get("/api/loans/999999")
                .header("Authorization", basic("mina"))), 404, "loan 999999 not found");
    }

    @Test
    void adminCreatesBookWithLocation() throws Exception {
        mvc.perform(post("/api/books")
                        .header("Authorization", basic("admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BOOK))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Test Book"));
    }

    @Test
    void ownerCanReturnOnlyCopyAndAnotherUserCanBorrowIt() throws Exception {
        mvc.perform(put("/api/loans/1")
                        .header("Authorization", basic("mina")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returned").value(true));

        borrow(1, 7).andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.owner").value("omar"))
                .andExpect(jsonPath("$.returned").value(false));
    }

    @Test
    void ownerDeletesLoanIs204() throws Exception {
        mvc.perform(delete("/api/loans/1")
                        .header("Authorization", basic("mina")))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void loginTokenWorksForMyLoans() throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"mina","password":"mina1234"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(body, "$.accessToken");
        mvc.perform(get("/api/loans/mine")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].owner").value("mina"))
                .andExpect(jsonPath("$[1].owner").value("mina"))
                .andExpect(jsonPath("$[2].owner").value("mina"));
    }
}
