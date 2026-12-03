package com.pawel.library;

import javax.sql.DataSource;
import org.springframework.http.MediaType;
import static org.hamcrest.Matchers.hasItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BookControllerTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private MockMvc mockMvc;

    @BeforeAll
    void initializeDatabase() {

        assertEquals("library_test_db",
                jdbcTemplate.queryForObject(
                        "SELECT current_database()", String.class));

        ResourceDatabasePopulator populator =
                new ResourceDatabasePopulator(
                        new FileSystemResource("database/drop.sql"),
                        new FileSystemResource("database/schema-test.sql")
                );

        populator.execute(dataSource);
    }

    @BeforeEach
    void setup() {

        ResourceDatabasePopulator populator =
                new ResourceDatabasePopulator(
                        new FileSystemResource("database/reset.sql"),
                        new FileSystemResource("database/data.sql")
                );

        populator.execute(dataSource);
    }

    @Test
    void shouldContainTenBooks() {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM public.books",
                Integer.class
        );

        assertEquals(10, count);
    }
    @Test
    void shouldReturnAllBooks() throws Exception {

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10))
                .andDo(print());
    }
    @Test
    void shouldReturnAllBooks2() throws Exception {

        mockMvc.perform(get("/books"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[?(@.id == 1)].bookName")
                        .value(hasItem("The Hobbit")))
                .andExpect(jsonPath("$[?(@.id == 1)].author")
                        .value(hasItem("J.R.R. Tolkien")));
    }
    @Test
    void shouldReturnBookById() throws Exception {

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.bookName").value("The Hobbit"))
                .andDo(print());
    }
    @Test
    void shouldReturnNotFound() throws Exception {

        mockMvc.perform(get("/books/999"))
                .andExpect(status().isNotFound());
    }
    @Test
    void shouldCreateBook() throws Exception {

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Test Book",
                                "author": "Test Author"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookName").value("Test Book"))
                .andExpect(jsonPath("$.author").value("Test Author"))
                .andExpect(jsonPath("$.availability").value("AVAILABLE"))
                .andExpect(jsonPath("$.borrowedBy").isEmpty())
                .andExpect(jsonPath("$.id").isNumber());

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM public.books",
                Integer.class
        );

        assertEquals(11, count);
    }

    @Test
    void shouldUpdateBook() throws Exception {

        mockMvc.perform(put("/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "bookName": "Updated Book",
                                "author": "Updated Author"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookName").value("Updated Book"))
                .andExpect(jsonPath("$.author").value("Updated Author"));

        String title = jdbcTemplate.queryForObject(
                "SELECT title FROM public.books WHERE id = 1",
                String.class
        );

        assertEquals("Updated Book", title);
    }
    @Test
    void shouldDeleteBook() throws Exception {

        mockMvc.perform(delete("/books/1"))
                .andExpect(status().isNoContent());

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM public.books",
                Integer.class
        );

        assertEquals(9, count);

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isNotFound());
    }
    @Test
    void shouldBorrowBook() throws Exception {

        mockMvc.perform(post("/books/1/borrow/2"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.availability").value("BORROWED"))
                .andExpect(jsonPath("$.borrowedBy.id").value(2));

        Integer userId = jdbcTemplate.queryForObject(
                "SELECT user_id FROM books WHERE id = 1",
                Integer.class
        );

        assertEquals(2, userId);
    }
    @Test
    void shouldRejectBorrowingAlreadyBorrowedBook() throws Exception {

        mockMvc.perform(post("/books/1/borrow/2"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/books/1/borrow/2"))
                .andExpect(status().isConflict());
    }
    @Test
    void shouldReturnBorrowedBook() throws Exception {

        mockMvc.perform(post("/books/1/borrow/2"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/books/1/return"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availability").value("AVAILABLE"))
                .andExpect(jsonPath("$.borrowedBy").isEmpty());

        Integer userId = jdbcTemplate.queryForObject(
                "SELECT user_id FROM books WHERE id = 1",
                Integer.class
        );

        assertNull(userId);
    }
}