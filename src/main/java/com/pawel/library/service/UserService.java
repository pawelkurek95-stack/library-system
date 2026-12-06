package com.pawel.library.service;

import com.pawel.library.Book;
import com.pawel.library.User;
import com.pawel.library.repository.BookRepository;
import com.pawel.library.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public UserService(UserRepository userRepository,BookRepository bookRepository) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    public User addUser(String name) {

        User user = new User(name);

        return userRepository.save(user);
    }
    public User getUserById(Integer id) {


        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + id
                ));
    }
    @Transactional
    public void deleteUser(Integer id) {

        User user = getUserById(id);

        if (bookRepository.existsByBorrowedById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a user with borrowed books"
            );
        }

        userRepository.delete(user);
    }
    public List<Book> getBorrowedBooks(Integer userId) {

        getUserById(userId);

        return bookRepository.findByBorrowedById(userId);
    }
}