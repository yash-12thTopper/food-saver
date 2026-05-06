package com.foodsaver.foodsaver_backend.repository;

import com.foodsaver.foodsaver_backend.entity.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByPhone(String phone);
}
