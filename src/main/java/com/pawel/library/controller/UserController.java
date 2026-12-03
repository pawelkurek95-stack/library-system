package com.pawel.library.controller;

import com.pawel.library.User;
import com.pawel.library.dto.CreateUserRequest;
import com.pawel.library.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User addUser(@RequestBody CreateUserRequest request) {

        return userService.addUser(request.name());
    }
}