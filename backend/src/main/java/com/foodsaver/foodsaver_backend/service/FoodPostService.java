package com.foodsaver.foodsaver_backend.service;

import com.foodsaver.foodsaver_backend.entity.FoodPost;
import com.foodsaver.foodsaver_backend.model.FoodStatus;
import com.foodsaver.foodsaver_backend.repository.FoodPostRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FoodPostService {

    private final FoodPostRepository foodPostRepository;

    public FoodPostService(FoodPostRepository foodPostRepository) {
        this.foodPostRepository = foodPostRepository;
    }

    public FoodPost addPost(FoodPost post) {
        if (post.getStatus() == null) {
            post.setStatus(FoodStatus.AVAILABLE);
        }

        return foodPostRepository.save(post);
    }

    public Iterable<FoodPost> getAllPosts() {
        return foodPostRepository.findAll();
    }

    public Iterable<FoodPost> getAvailablePosts() {
        return foodPostRepository.findByStatus(FoodStatus.AVAILABLE);
    }

    public Optional<FoodPost> acceptPost(Long id) {
        Optional<FoodPost> foodPost = foodPostRepository.findById(id);

        if (foodPost.isEmpty()) {
            return Optional.empty();
        }

        FoodPost post = foodPost.get();
        post.setStatus(FoodStatus.PICKED);
        return Optional.of(foodPostRepository.save(post));
    }
}
