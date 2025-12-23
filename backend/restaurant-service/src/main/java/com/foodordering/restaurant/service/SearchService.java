package com.foodordering.restaurant.service;

import com.foodordering.restaurant.dto.MenuItemResponse;
import com.foodordering.restaurant.dto.RestaurantResponse;
import com.foodordering.restaurant.model.Restaurant;
import com.foodordering.restaurant.repository.MenuItemRepository;
import com.foodordering.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    // Restaurant Search

    public List<RestaurantResponse> searchRestaurantsByName(String query) {
        return restaurantRepository.searchByName(query)
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantResponse> searchRestaurantsByLocation(String query) {
        return restaurantRepository.searchByAddress(query)
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantResponse> getRestaurantsByRating(Double minRating) {
        return restaurantRepository.findByMinimumRating(minRating)
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    public List<RestaurantResponse> getAllActiveRestaurants() {
        return restaurantRepository.findByIsActiveTrue()
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    // Menu Item Search

    public List<MenuItemResponse> searchMenuItems(String query) {
        return menuItemRepository.searchByName(query)
                .stream()
                .map(item -> mapToMenuItemResponse(item, item.getMenu().getRestaurant().getRestaurantId()))
                .collect(Collectors.toList());
    }

    // Helper Methods

    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        return RestaurantResponse.builder()
                .restaurantId(restaurant.getRestaurantId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .phone(restaurant.getPhone())
                .email(restaurant.getEmail())
                .description(restaurant.getDescription())
                .rating(restaurant.getRating())
                .isActive(restaurant.getIsActive())
                .build();
    }

    private MenuItemResponse mapToMenuItemResponse(com.foodordering.restaurant.model.MenuItem item, String restaurantId) {
        return MenuItemResponse.builder()
                .itemId(item.getItemId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .image(item.getImage())
                .isAvailable(item.getIsAvailable())
                .preparationTime(item.getPreparationTime())
                .restaurantId(restaurantId)
                .build();
    }
}
