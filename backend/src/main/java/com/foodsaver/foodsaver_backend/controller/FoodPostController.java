package com.foodsaver.foodsaver_backend.controller;

import com.foodsaver.foodsaver_backend.entity.FoodPost;
import com.foodsaver.foodsaver_backend.repository.FoodPostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/food")
public class FoodPostController {

    @Autowired
    private FoodPostRepository foodPostRepository;

    // Add food post
    @PostMapping("/add")
    public FoodPost addFood(@RequestBody FoodPost foodPost) {
        if(foodPost.getStatus() == null){
            foodPost.setStatus("AVAILABLE");   // 🔥 REQUIRED
        }

        return foodPostRepository.save(foodPost);
    }

 

    // Get all food posts
    @GetMapping("/all")
    public Iterable<FoodPost> getAllFood() {
        return foodPostRepository.findAll();
    }

    @GetMapping("/available")
    public Iterable<FoodPost> getAvailableFood() {
        return foodPostRepository.findByStatus("AVAILABLE");
    }

    @PutMapping("/accept/{id}")
    public FoodPost acceptFood(@PathVariable Long id) {
    FoodPost food = foodPostRepository.findById(id).orElse(null);

    if (food != null) {
        food.setStatus("PICKED");
        return foodPostRepository.save(food);
    }

    return null;
    }
}
