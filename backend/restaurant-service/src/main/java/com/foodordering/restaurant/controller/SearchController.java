package com.foodordering.restaurant.controller;

import com.foodordering.restaurant.dto.MenuItemResponse;
import com.foodordering.restaurant.dto.RestaurantResponse;
import com.foodordering.restaurant.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    // Restaurant Search Endpoints

    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantResponse>> searchRestaurants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minRating) {

        if (name != null && !name.isBlank()) {
            List<RestaurantResponse> restaurants = searchService.searchRestaurantsByName(name);
            return ResponseEntity.ok(restaurants);
        }

        if (location != null && !location.isBlank()) {
            List<RestaurantResponse> restaurants = searchService.searchRestaurantsByLocation(location);
            return ResponseEntity.ok(restaurants);
        }

        if (minRating != null) {
            List<RestaurantResponse> restaurants = searchService.getRestaurantsByRating(minRating);
            return ResponseEntity.ok(restaurants);
        }

        // If no search criteria provided, return all active restaurants
        List<RestaurantResponse> restaurants = searchService.getAllActiveRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/restaurants/by-name")
    public ResponseEntity<List<RestaurantResponse>> searchRestaurantsByName(@RequestParam String query) {
        List<RestaurantResponse> restaurants = searchService.searchRestaurantsByName(query);
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/restaurants/by-location")
    public ResponseEntity<List<RestaurantResponse>> searchRestaurantsByLocation(@RequestParam String query) {
        List<RestaurantResponse> restaurants = searchService.searchRestaurantsByLocation(query);
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/restaurants/by-rating")
    public ResponseEntity<List<RestaurantResponse>> searchRestaurantsByRating(@RequestParam Double minRating) {
        List<RestaurantResponse> restaurants = searchService.getRestaurantsByRating(minRating);
        return ResponseEntity.ok(restaurants);
    }

    // Menu Item Search Endpoint

    @GetMapping("/menu-items")
    public ResponseEntity<List<MenuItemResponse>> searchMenuItems(@RequestParam String query) {
        List<MenuItemResponse> items = searchService.searchMenuItems(query);
        return ResponseEntity.ok(items);
    }
}
