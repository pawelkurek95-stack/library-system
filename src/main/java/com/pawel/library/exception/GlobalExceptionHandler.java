package com.pawel.library.exception;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // If two requests try to change the same resource at the same time,
// Hibernate prevents one from overwriting the other's changes.
// Instead of returning a generic 500 server error, we return 409
// to let the client know there was a conflict.
// This only handles optimistic locking exceptions, not other errors.

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLocking(
            OptimisticLockingFailureException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "The resource was modified by another request. Please refresh and try again."
        );
    }
}