package com.foodsaver.foodsaver_backend;

import com.foodsaver.foodsaver_backend.entity.User;
import com.foodsaver.foodsaver_backend.exception.DuplicatePhoneException;
import com.foodsaver.foodsaver_backend.repository.UserRepository;
import com.foodsaver.foodsaver_backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Spy
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private UserService userService;

    @Test
    void register_savesHashedPassword() {
        User user = new User();
        user.setPhone("9999999999");
        user.setPassword("secret");

        when(userRepository.findByPhone("9999999999")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.register(user);

        assertNotEquals("secret", savedUser.getPassword());
        assertTrue(passwordEncoder.matches("secret", savedUser.getPassword()));
        verify(userRepository).save(user);
    }

    @Test
    void login_returnsEmptyOptional_whenPasswordWrong() {
        User existingUser = userWithEncodedPassword("9999999999", "correct-password");

        when(userRepository.findByPhone("9999999999")).thenReturn(Optional.of(existingUser));

        Optional<User> result = userService.login("9999999999", "wrong-password");

        assertTrue(result.isEmpty());
    }

    @Test
    void login_returnsUser_whenCredentialsCorrect() {
        User existingUser = userWithEncodedPassword("9999999999", "correct-password");

        when(userRepository.findByPhone("9999999999")).thenReturn(Optional.of(existingUser));

        Optional<User> result = userService.login("9999999999", "correct-password");

        assertTrue(result.isPresent());
        assertEquals(existingUser, result.get());
    }

    @Test
    void register_throwsDuplicatePhoneException_whenPhoneExists() {
        User user = new User();
        user.setPhone("9999999999");
        user.setPassword("secret");

        when(userRepository.findByPhone("9999999999")).thenReturn(Optional.of(new User()));

        assertThrows(DuplicatePhoneException.class, () -> userService.register(user));
        verify(userRepository, never()).save(any(User.class));
    }

    private User userWithEncodedPassword(String phone, String rawPassword) {
        User user = new User();
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(rawPassword));
        return user;
    }
}
