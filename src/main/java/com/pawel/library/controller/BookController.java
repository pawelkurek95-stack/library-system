package com.pawel.library.controller;

import com.pawel.library.Book;
import com.pawel.library.dto.BookResponse;
import com.pawel.library.dto.CreateBookRequest;
import com.pawel.library.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookResponse> getAllBooks() {
        return bookService.getAllBooks()
                .stream()
                .map(BookResponse::from)
                .toList();
    }
    @GetMapping("/{id}")
    public BookResponse getBookById(@PathVariable Integer id) {
        return BookResponse.from(bookService.getBookById(id));
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@RequestBody CreateBookRequest request) {

        return bookService.addBook(
                request.title(),
                request.author()
        );
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Integer id) {
        bookService.deleteBook(id);
    }

    @PutMapping("/{id}")
    public Book updateBook(
            @PathVariable Integer id,
            @RequestBody Book updatedBook
    ) {
        return bookService.updateBook(id, updatedBook);
    }
    @PostMapping("/{bookId}/borrow/{userId}")
    public Book borrowBook(
            @PathVariable Integer bookId,
            @PathVariable Integer userId) {

        return bookService.borrowBook(bookId, userId);
    }

    @PostMapping("/{bookId}/return")
    public Book returnBook(@PathVariable Integer bookId) {

        return bookService.returnBook(bookId);
    }

}