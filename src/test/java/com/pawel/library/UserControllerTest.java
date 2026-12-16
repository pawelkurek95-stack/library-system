package com.pawel.library;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DataSource dataSource;

    @BeforeAll
    void setupDatabase() {

        assertEquals(
                "library_test_db",
                jdbcTemplate.queryForObject(
                        "SELECT current_database()", String.class
                )
        );

        new ResourceDatabasePopulator(
                new FileSystemResource("database/drop.sql"),
                new FileSystemResource("database/schema-test.sql")
        ).execute(dataSource);
    }

    @BeforeEach
    void resetDatabase() {

        new ResourceDatabasePopulator(
                new FileSystemResource("database/reset.sql"),
                new FileSystemResource("database/data.sql")
        ).execute(dataSource);
    }
    @Test
    void shouldCreateUser() throws Exception {

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                .content("""
    {
        "name": "David",
        "email": "david@example.com",
        "password": "TestPassword123!"
    }
    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("David"))
                .andExpect(jsonPath("$.email").value("david@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class,
                "david@example.com"
        );

        assertEquals(1, count);
        String storedHash = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM users WHERE email = ?",
                String.class,
                "david@example.com"
        );

        assertNotNull(storedHash);

        assertNotEquals("TestPassword123!", storedHash);

        assertTrue(passwordEncoder.matches(
                "TestPassword123!", storedHash
        ));

        assertFalse(passwordEncoder.matches(
                "WrongPassword123!", storedHash
        ));
    }
    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                .content("""
    {
        "name": "David",
        "email": "james@example.com",
        "password": "TestPassword123!"
    }
    """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail")
                        .value("Email address is already registered"));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class,
                "james@example.com"
        );

        assertEquals(1, count);
    }
    @Test
    void shouldPreventConcurrentDuplicateRegistration() throws Exception {

        int numberOfRequests = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfRequests);

        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<Integer>> results = new ArrayList<>();

        try {
            for (int i = 0; i < numberOfRequests; i++) {

                results.add(executor.submit(() -> {

                    startLatch.await();

                    return mockMvc.perform(post("/users")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("""
    {
        "name": "David",
        "email": "david@example.com",
        "password": "TestPassword123!"
    }
    """))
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

                if (status == 201) {
                    successful++;
                }

                if (status == 409) {
                    conflicts++;
                }
            }

            assertEquals(1, successful);
            assertEquals(9, conflicts);

            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM users WHERE email = ?",
                    Integer.class,
                    "david@example.com"
            );

            assertEquals(1, count);

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldNormalizeEmail() throws Exception {

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
    {
        "name": "David",
        "email": "david@example.com",
        "password": "TestPassword123!"
    }
    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email")
                        .value("david@example.com"));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class,
                "david@example.com"
        );

        assertEquals(1, count);
    }
    @Test
    void shouldRejectDuplicateEmailRegardlessOfCase() throws Exception {

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
    {
        "name": "David",
         "email": "JAMES@EXAMPLE.COM",
        "password": "TestPassword123!"
    }
    """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Email address is already registered"));
    }
    @Test
    void shouldRejectMissingPassword() throws Exception {

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "name": "David",
                        "email": "david@example.com"
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.password").exists());

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class,
                "david@example.com"
        );

        assertEquals(0, count);
    }
    @Test
    void shouldRejectPasswordExceedingByteLimit() throws Exception {

        String password = "ą".repeat(40);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "name": "David",
                        "email": "david@example.com",
                        "password": "%s"
                    }
                    """.formatted(password)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.passwordLengthValid").exists());
    }
    @Test
    void shouldRejectUnauthenticatedAccessToUsers() throws Exception {

        mockMvc.perform(get("/users"))
                .andExpect(status().isForbidden());
    }
    @Test
    @WithMockUser(username = "james@example.com", roles = "ADMIN")
    void shouldAllowAuthenticatedAccessToUsers() throws Exception {

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk());
    }
}