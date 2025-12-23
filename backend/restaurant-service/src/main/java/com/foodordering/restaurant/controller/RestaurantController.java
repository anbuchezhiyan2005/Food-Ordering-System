package com.foodordering.restaurant.controller;

import com.foodordering.common.dto.ApiResponse;
import com.foodordering.restaurant.dto.CreateMenuItemRequest;
import com.foodordering.restaurant.dto.CreateRestaurantRequest;
import com.foodordering.restaurant.dto.MenuItemResponse;
import com.foodordering.restaurant.model.Restaurant;
import com.foodordering.restaurant.service.MenuItemService;
import com.foodordering.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final MenuItemService menuItemService;

    @PostMapping
    public ResponseEntity<ApiResponse<Restaurant>> registerRestaurant(@RequestBody CreateRestaurantRequest request) {
        Restaurant registered = restaurantService.registerRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(registered, "Restaurant registered successfully with menu items"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Restaurant>>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllActiveRestaurants();
        return ResponseEntity.ok(ApiResponse.success(restaurants, "Restaurants retrieved successfully"));
    }

    @GetMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<Restaurant>> getRestaurant(@PathVariable String restaurantId) {
        return restaurantService.getRestaurantById(restaurantId)
                .map(restaurant -> ResponseEntity.ok(ApiResponse.success(restaurant, "Restaurant retrieved successfully")))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<Restaurant>> updateRestaurant(
            @PathVariable String restaurantId,
            @RequestBody Restaurant restaurant) {
        Restaurant updated = restaurantService.updateRestaurant(restaurantId, restaurant);
        return ResponseEntity.ok(ApiResponse.success(updated, "Restaurant updated successfully"));
    }

    @DeleteMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<Void>> deleteRestaurant(@PathVariable String restaurantId) {
        restaurantService.deleteRestaurant(restaurantId);
        return ResponseEntity.ok(ApiResponse.success(null, "Restaurant deleted successfully"));
    }

    @PostMapping("/{restaurantId}/menu")
    public ResponseEntity<ApiResponse<MenuItemResponse>> addMenuItemToRestaurant(
            @PathVariable String restaurantId,
            @RequestBody CreateMenuItemRequest request) {
        MenuItemResponse created = menuItemService.createMenuItemForRestaurant(restaurantId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Menu item added successfully"));
    }
}
