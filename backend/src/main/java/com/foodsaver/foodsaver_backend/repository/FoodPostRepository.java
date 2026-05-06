package com.foodsaver.foodsaver_backend.repository;

import com.foodsaver.foodsaver_backend.entity.FoodPost;
import com.foodsaver.foodsaver_backend.model.FoodStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoodPostRepository extends JpaRepository<FoodPost, Long> {

    List<FoodPost> findByStatus(FoodStatus status);
}
