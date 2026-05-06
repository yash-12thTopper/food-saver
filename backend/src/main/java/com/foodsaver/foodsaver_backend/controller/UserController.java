package com.foodsaver.foodsaver_backend.controller;

import com.foodsaver.foodsaver_backend.entity.User;
import com.foodsaver.foodsaver_backend.repository.UserRepository;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")   // 🔥 IMPORTANT for mobile app
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // ---------------- REGISTER ----------------
    @PostMapping("/register")
    public User registerUser(@RequestBody User user) {
        return userRepository.save(user);
    }

    // ---------------- LOGIN ----------------
    @PostMapping("/login")
    public Map<String, Object> loginUser(@RequestBody User user) {

        Map<String, Object> response = new HashMap<>();

        User existingUser = userRepository.findByPhone(user.getPhone());

        if (existingUser != null && existingUser.getPassword().equals(user.getPassword())) {

            response.put("status", "Success");
            response.put("userId", existingUser.getId());
            response.put("role", existingUser.getRole());

        } else {
            response.put("status", "Failed");
        }

        return response;
    }

    // ---------------- GET ALL USERS ----------------
    @GetMapping("/all")
    public Iterable<User> getAllUsers() {
        return userRepository.findAll();
    }
}