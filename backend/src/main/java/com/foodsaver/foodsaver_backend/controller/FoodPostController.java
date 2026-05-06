package com.foodsaver.foodsaver_backend.controller;

import com.foodsaver.foodsaver_backend.entity.FoodPost;
import com.foodsaver.foodsaver_backend.service.FoodPostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/food")
@CrossOrigin(origins = "*")
public class FoodPostController {

    private final FoodPostService foodPostService;

    public FoodPostController(FoodPostService foodPostService) {
        this.foodPostService = foodPostService;
    }

    @PostMapping("/add")
    public FoodPost addFood(@RequestBody FoodPost foodPost) {
        return foodPostService.addPost(foodPost);
    }

    @GetMapping("/all")
    public Iterable<FoodPost> getAllFood() {
        return foodPostService.getAllPosts();
    }

    @GetMapping("/available")
    public Iterable<FoodPost> getAvailableFood() {
        return foodPostService.getAvailablePosts();
    }

    @PutMapping("/accept/{id}")
    public ResponseEntity<FoodPost> acceptFood(@PathVariable Long id) {
        return foodPostService.acceptPost(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
