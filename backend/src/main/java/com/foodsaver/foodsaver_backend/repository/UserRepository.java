package com.foodsaver.foodsaver_backend.repository;

import com.foodsaver.foodsaver_backend.entity.User;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<User, Long> {
    User findByPhone(String phone);
}
