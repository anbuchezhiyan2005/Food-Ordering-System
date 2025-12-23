package com.foodordering.restaurant.service;

import com.foodordering.common.utils.IdGenerator;
import com.foodordering.restaurant.dto.CreateRestaurantRequest;
import com.foodordering.restaurant.model.Menu;
import com.foodordering.restaurant.model.MenuItem;
import com.foodordering.restaurant.model.Restaurant;
import com.foodordering.restaurant.repository.MenuItemRepository;
import com.foodordering.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public Restaurant registerRestaurant(CreateRestaurantRequest request) {
        // Create and save restaurant
        Restaurant restaurant = Restaurant.builder()
                .restaurantId(IdGenerator.generateRestaurantId())
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .description(request.getDescription())
                .isActive(true)
                .rating(0.0)
                .menus(new ArrayList<>())
                .build();

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        // Create default menu if menu items are provided
        if (request.getMenuItems() != null && !request.getMenuItems().isEmpty()) {
            Menu defaultMenu = Menu.builder()
                    .menuId(IdGenerator.generateId("MENU"))
                    .restaurant(savedRestaurant)
                    .name("Default Menu")
                    .description("Default menu for " + savedRestaurant.getName())
                    .isActive(true)
                    .build();

            // Create menu items for the restaurant
            List<MenuItem> menuItems = new ArrayList<>();
            for (CreateRestaurantRequest.MenuItemRequest itemRequest : request.getMenuItems()) {
                MenuItem menuItem = MenuItem.builder()
                        .itemId(IdGenerator.generateId("ITEM"))
                        .menu(defaultMenu)
                        .name(itemRequest.getName())
                        .description(itemRequest.getDescription())
                        .price(itemRequest.getPrice())
                        .image(itemRequest.getImage())
                        .isAvailable(itemRequest.getIsAvailable() != null ? itemRequest.getIsAvailable() : true)
                        .build();
                menuItems.add(menuItem);
            }

            defaultMenu.setMenuItems(menuItems);
            savedRestaurant.getMenus().add(defaultMenu);
            restaurantRepository.save(savedRestaurant);
        }

        return savedRestaurant;
    }

    public Restaurant registerRestaurant(Restaurant restaurant) {
        restaurant.setRestaurantId(IdGenerator.generateRestaurantId());
        restaurant.setIsActive(true);
        return restaurantRepository.save(restaurant);
    }

    public Optional<Restaurant> getRestaurantById(String restaurantId) {
        return restaurantRepository.findByRestaurantId(restaurantId);
    }

    public List<Restaurant> getAllActiveRestaurants() {
        return restaurantRepository.findByIsActiveTrue();
    }

    public Restaurant updateRestaurant(String restaurantId, Restaurant updatedRestaurant) {
        return restaurantRepository.findByRestaurantId(restaurantId)
                .map(restaurant -> {
                    restaurant.setName(updatedRestaurant.getName());
                    restaurant.setAddress(updatedRestaurant.getAddress());
                    restaurant.setPhone(updatedRestaurant.getPhone());
                    restaurant.setEmail(updatedRestaurant.getEmail());
                    restaurant.setDescription(updatedRestaurant.getDescription());
                    return restaurantRepository.save(restaurant);
                })
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
    }

    public void deleteRestaurant(String restaurantId) {
        restaurantRepository.findByRestaurantId(restaurantId)
                .ifPresent(restaurant -> {
                    restaurant.setIsActive(false);
                    restaurantRepository.save(restaurant);
                });
    }
}
