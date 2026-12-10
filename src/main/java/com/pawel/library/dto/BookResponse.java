package com.pawel.library.dto;

import com.pawel.library.Book;
import com.pawel.library.Status;

public record BookResponse(
        Integer id,
        String bookName,
        String author,
        Status availability
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getBookName(),
                book.getAuthor(),
                book.getAvailability()
        );
    }
}