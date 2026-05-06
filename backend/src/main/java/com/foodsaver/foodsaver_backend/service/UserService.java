package com.foodsaver.foodsaver_backend.service;

import com.foodsaver.foodsaver_backend.entity.User;
import com.foodsaver.foodsaver_backend.exception.DuplicatePhoneException;
import com.foodsaver.foodsaver_backend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(User user) {
        if (userRepository.findByPhone(user.getPhone()).isPresent()) {
            throw new DuplicatePhoneException(user.getPhone());
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public Optional<User> login(String phone, String password) {
        if (phone == null || password == null) {
            return Optional.empty();
        }

        return userRepository.findByPhone(phone)
            .filter(existingUser -> passwordEncoder.matches(password, existingUser.getPassword()));
    }

    public Iterable<User> findAll() {
        return userRepository.findAll();
    }
}
