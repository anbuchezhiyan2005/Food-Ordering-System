package com.foodordering.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateRestaurantRequest {

    private String name;
    private String address;
    private String phone;
    private String email;
    private String description;
    private List<MenuItemRequest> menuItems;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuItemRequest {
        private String name;
        private String description;
        private Double price;
        private String image;
        private Boolean isAvailable;
    }
}
