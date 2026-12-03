package com.pawel.library.service;

import com.pawel.library.User;
import com.pawel.library.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User addUser(String name) {

        User user = new User(name);

        return userRepository.save(user);
    }
}