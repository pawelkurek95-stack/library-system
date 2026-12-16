package com.pawel.library;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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
    @WithMockUser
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
    @WithMockUser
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
    @WithMockUser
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
    @WithMockUser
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
    @WithMockUser
    void shouldRejectBorrowingAlreadyBorrowedBook() throws Exception {

        mockMvc.perform(post("/books/1/borrow/2"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/books/1/borrow/2"))
                .andExpect(status().isConflict());
    }
    @Test
    @WithMockUser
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
    /*
     * Tests whether multiple users' requests can borrow the same book concurrently.
     *
     * ExecutorService creates a pool of worker threads so that requests
     * can be executed concurrently rather than one after another.
     *
     * executor.submit() accepts a lambda (Callable), schedules it for
     * execution and immediately returns a Future<Integer>.
     * The Future represents the HTTP status code that will become
     * available once the request finishes.
     *
     * Each Future is stored in a list without waiting for its result.
     * CountDownLatch acts as a starting gate, blocking worker threads
     * at await() until the main thread finishes submitting all tasks.
     * Calling countDown() releases the workers, allowing their
     * requests to run concurrently.
     *
     * We then use Future.get() to wait for each task to finish
     * and retrieve its HTTP status code.
     *
     * Expected results:
     * - 1 successful request (HTTP 200).
     * - 9 rejected requests (HTTP 409).
     * - Database version increases exactly once.
     *
     * The version check confirms that only one modification was
     * committed to the database.
     *
     * Finally, we shut down the executor to clean up worker threads,
     * even if the test fails.
     *
     * Note: Concurrent execution does not guarantee that every request
     * reads the same database version. Some requests may be rejected
     * by the availability check rather than optimistic locking.
     */


    @Test
    void shouldPreventConcurrentBorrowing() throws Exception {

        int numberOfRequests = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfRequests);

        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<Integer>> results = new ArrayList<>();

        Long initialVersion = jdbcTemplate.queryForObject(
                "SELECT version FROM books WHERE id = 1",
                Long.class
        );

        try {
            for (int i = 0; i < numberOfRequests; i++) {

                results.add(executor.submit(() -> {

                    startLatch.await();

                    return mockMvc.perform(post("/books/1/borrow/2").with(user("anna@example.com").roles("USER")))
                            .andReturn()
                            .getResponse()
                            .getStatus();
                }));
            }

            startLatch.countDown();

            int successful = 0;
            int conflicts = 0;

            for (Future<Integer> result : results) {

                int status = result.get(10, TimeUnit.SECONDS);

                if (status == 200) {
                    successful++;
                }

                if (status == 409) {
                    conflicts++;
                }
            }

            assertEquals(1, successful);
            assertEquals(9, conflicts);

            Long finalVersion = jdbcTemplate.queryForObject(
                    "SELECT version FROM books WHERE id = 1",
                    Long.class
            );

            assertEquals(initialVersion + 1, finalVersion);

        } finally {
            executor.shutdownNow();
        }
    }
}