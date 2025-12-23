package com.foodordering.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponse {
    private String restaurantId;
    private String name;
    private String address;
    private String phone;
    private String email;
    private String description;
    private Double rating;
    private Boolean isActive;
}
