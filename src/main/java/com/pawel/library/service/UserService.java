package com.pawel.library.service;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.pawel.library.Book;
import com.pawel.library.User;
import com.pawel.library.exception.DuplicateEmailException;
import com.pawel.library.repository.BookRepository;
import com.pawel.library.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       BookRepository bookRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Transactional
    public User updateUser(Integer id, String name) {
        User user = getUserById(id);
        user.changeName(name);
        return user;
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public User addUser(String name, String email, String password) {

        String normalizedEmail = normalizeEmail(email);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException(
                    "Email address is already registered"
            );
        }

        String passwordHash = passwordEncoder.encode(password);

        return userRepository.save(
                new User(name, normalizedEmail, passwordHash)
        );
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

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Book> getBorrowedBooks(Integer userId) {

        getUserById(userId);

        return bookRepository.findByBorrowedById(userId);
    }
}