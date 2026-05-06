package com.foodsaver.foodsaver_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "food_posts")
public class FoodPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String foodType;
    private String foodDescription;
    private String quantity;
    private String pickupDeadline;
    private String status;

    private Long donorId;

    public FoodPost() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFoodType() { return foodType; }
    public void setFoodType(String foodType) { this.foodType = foodType; }

    public String getFoodDescription() { return foodDescription; }
    public void setFoodDescription(String foodDescription) { this.foodDescription = foodDescription; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public String getPickupDeadline() { return pickupDeadline; }
    public void setPickupDeadline(String pickupDeadline) { this.pickupDeadline = pickupDeadline; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }
}