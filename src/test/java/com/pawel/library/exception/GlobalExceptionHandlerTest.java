package com.pawel.library.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    @Test
    void shouldReturnConflictWhenEmailConstraintIsViolated() {

        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ConstraintViolationException cause =
                new ConstraintViolationException(
                        "Duplicate email",
                        new SQLException("Duplicate key", "23505"),
                        "users_email_unique"
                );

        DataIntegrityViolationException exception =
                new DataIntegrityViolationException(
                        "Database integrity violation",
                        cause
                );

        ProblemDetail response =
                handler.handleDataIntegrityViolation(exception);

        assertEquals(409, response.getStatus());

        assertEquals(
                "Email address is already registered",
                response.getDetail()
        );
    }


    @Test
    void shouldReturnConflictWhenDuplicateEmailExceptionIsThrown() {

        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        DuplicateEmailException exception =
                new DuplicateEmailException(
                        "Email address is already registered"
                );

        ProblemDetail response =
                handler.handleDuplicateEmail(exception);

        assertEquals(409, response.getStatus());

        assertEquals(
                "Email address is already registered",
                response.getDetail()
        );
    }
}
