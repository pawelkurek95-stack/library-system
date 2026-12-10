package com.pawel.library.dto;

import com.pawel.library.Book;
import com.pawel.library.Status;

public record AdminBookResponse(
        Integer id,
        String bookName,
        String author,
        Status availability,
        UserResponse borrowedBy
) {
    public static AdminBookResponse from(Book book) {
        return new AdminBookResponse(
                book.getId(),
                book.getBookName(),
                book.getAuthor(),
                book.getAvailability(),
                book.getBorrowedBy() == null
                        ? null
                        : UserResponse.from(book.getBorrowedBy())
        );
    }
}