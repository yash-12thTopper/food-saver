package com.foodsaver.foodsaver_backend.controller;

import com.foodsaver.foodsaver_backend.entity.User;
import com.foodsaver.foodsaver_backend.exception.DuplicatePhoneException;
import com.foodsaver.foodsaver_backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            return ResponseEntity.ok(userService.register(user));
        } catch (DuplicatePhoneException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
        }
    }

    @PostMapping("/login")
    public Map<String, Object> loginUser(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();

        userService.login(user.getPhone(), user.getPassword())
            .ifPresentOrElse(existingUser -> {
                response.put("status", "success");
                response.put("userId", existingUser.getId());
                response.put("role", existingUser.getRole());
            }, () -> response.put("status", "failed"));

        return response;
    }

    @GetMapping("/all")
    public Iterable<User> getAllUsers() {
        return userService.findAll();
    }
}
