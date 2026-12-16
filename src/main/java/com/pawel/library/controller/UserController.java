package com.pawel.library.controller;

import com.pawel.library.Book;
import com.pawel.library.User;
import com.pawel.library.dto.BookResponse;
import com.pawel.library.dto.CreateUserRequest;
import com.pawel.library.dto.UpdateUserRequest;
import com.pawel.library.dto.UserResponse;
import com.pawel.library.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse addUser(
            @Valid @RequestBody CreateUserRequest request) {

        return UserResponse.from(
                userService.addUser(
                        request.name(),
                        request.email(),
                        request.password()
                )
        );
    }
    @PutMapping("/{id}")
    public UserResponse updateUser(
            @PathVariable Integer id,
            @Valid   @RequestBody UpdateUserRequest request
    ) {
        return UserResponse.from(
                userService.updateUser(id, request.name())
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);

    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Integer id) {
        return UserResponse.from(userService.getUserById(id));
    }

    @GetMapping("/{id}/books")
    public List<BookResponse> getBorrowedBooks(@PathVariable Integer id) {
        return userService.getBorrowedBooks(id)
                .stream()
                .map(BookResponse::from)
                .toList();
    }

}