package com.pawel.library.service;

import com.pawel.library.Book;
import com.pawel.library.Status;
import com.pawel.library.User;
import com.pawel.library.repository.BookRepository;
import com.pawel.library.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LibraryService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public LibraryService(BookRepository bookRepository,
                          UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Integer id) {
        return bookRepository.findById(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Book not found with ID: " + id
        ));
    }
    public Book addBook(String title, String author) {

        Book book = new Book(title, author);
        //book.setAvailability(Status.AVAILABLE);
        return bookRepository.save(book);
    }




    @Transactional
    public void deleteBook(Integer id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found with ID: " + id
                ));

        bookRepository.delete(book);
    }

    @Transactional
    public Book updateBook(Integer id, Book updatedBook) {

        Book existingBook = getBookById(id);

        existingBook.setBookName(updatedBook.getBookName());
        existingBook.setAuthor(updatedBook.getAuthor());

        return existingBook;
    }

    @Transactional
    public Book returnBook(Integer bookId) {

        Book book = getBookById(bookId);

        User user = book.getBorrowedBy();

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book is not borrowed"
            );
        }

        user.returnBook(book);
        return book;
    }

    @Transactional
    public Book borrowBook(Integer bookId, Integer userId) {

        Book book = getBookById(bookId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + userId
                ));

        if (book.getAvailability() == Status.BORROWED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book is already borrowed"
            );
        }

        user.borrowBook(book);

        return book;
    }
}