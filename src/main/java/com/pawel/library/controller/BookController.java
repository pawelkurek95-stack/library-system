package com.pawel.library.controller;

import com.pawel.library.Book;
import com.pawel.library.dto.CreateBookRequest;
import com.pawel.library.service.LibraryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final LibraryService libraryService;

    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return libraryService.getAllBooks();
    }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Integer id) {
        return libraryService.getBookById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@RequestBody CreateBookRequest request) {

        return libraryService.addBook(
                request.title(),
                request.author()
        );
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Integer id) {
        libraryService.deleteBook(id);
    }

    @PutMapping("/{id}")
    public Book updateBook(
            @PathVariable Integer id,
            @RequestBody Book updatedBook
    ) {
        return libraryService.updateBook(id, updatedBook);
    }
    @PostMapping("/{bookId}/borrow/{userId}")
    public Book borrowBook(
            @PathVariable Integer bookId,
            @PathVariable Integer userId) {

        return libraryService.borrowBook(bookId, userId);
    }

    @PostMapping("/{bookId}/return")
    public Book returnBook(@PathVariable Integer bookId) {

        return libraryService.returnBook(bookId);
    }

}