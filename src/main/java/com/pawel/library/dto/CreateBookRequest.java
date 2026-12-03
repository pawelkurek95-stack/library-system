package com.pawel.library.dto;

public record CreateBookRequest(
        String title,
        String author
) {}