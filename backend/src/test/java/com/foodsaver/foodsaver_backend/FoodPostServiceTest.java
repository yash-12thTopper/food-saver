package com.foodsaver.foodsaver_backend;

import com.foodsaver.foodsaver_backend.entity.FoodPost;
import com.foodsaver.foodsaver_backend.model.FoodStatus;
import com.foodsaver.foodsaver_backend.repository.FoodPostRepository;
import com.foodsaver.foodsaver_backend.service.FoodPostService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FoodPostServiceTest {

    @Mock
    private FoodPostRepository foodPostRepository;

    @InjectMocks
    private FoodPostService foodPostService;

    @Test
    void addPost_setsStatusToAvailable_whenStatusIsNull() {
        FoodPost post = new FoodPost();

        when(foodPostRepository.save(any(FoodPost.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FoodPost savedPost = foodPostService.addPost(post);

        assertEquals(FoodStatus.AVAILABLE, savedPost.getStatus());
        verify(foodPostRepository).save(post);
    }

    @Test
    void acceptPost_returnsEmpty_whenIdNotFound() {
        when(foodPostRepository.findById(42L)).thenReturn(Optional.empty());

        Optional<FoodPost> result = foodPostService.acceptPost(42L);

        assertTrue(result.isEmpty());
        verify(foodPostRepository, never()).save(any(FoodPost.class));
    }

    @Test
    void acceptPost_setsStatusToPicked_whenFound() {
        FoodPost post = new FoodPost();
        post.setStatus(FoodStatus.AVAILABLE);

        when(foodPostRepository.findById(42L)).thenReturn(Optional.of(post));
        when(foodPostRepository.save(any(FoodPost.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<FoodPost> result = foodPostService.acceptPost(42L);

        assertTrue(result.isPresent());
        assertEquals(FoodStatus.PICKED, result.get().getStatus());
        verify(foodPostRepository).save(post);
    }
}
