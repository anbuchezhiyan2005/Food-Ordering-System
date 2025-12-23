package com.foodordering.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemResponse {
    private String itemId;
    private String name;
    private String description;
    private Double price;
    private String image;
    private Boolean isAvailable;
    private Integer preparationTime;
    private String restaurantId;
}
