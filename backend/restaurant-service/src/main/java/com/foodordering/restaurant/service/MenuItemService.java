package com.foodordering.restaurant.service;

import com.foodordering.common.exceptions.InvalidInputException;
import com.foodordering.common.exceptions.ResourceNotFoundException;
import com.foodordering.common.utils.IdGenerator;
import com.foodordering.restaurant.dto.CreateMenuItemRequest;
import com.foodordering.restaurant.dto.MenuItemResponse;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuItemResponse createMenuItem(CreateMenuItemRequest request) {
        // Validate input
        validateMenuItemInput(request);

        // Get restaurant
        Restaurant restaurant = restaurantRepository.findByRestaurantId(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + request.getRestaurantId()));

        // Get or create default menu
        Menu menu = restaurant.getMenus().stream()
                .filter(m -> m.getName().equals("Default Menu"))
                .findFirst()
                .orElseGet(() -> {
                    Menu newMenu = Menu.builder()
                            .menuId(IdGenerator.generateId("MENU"))
                            .restaurant(restaurant)
                            .name("Default Menu")
                            .description("Default menu for " + restaurant.getName())
                            .isActive(true)
                            .menuItems(new ArrayList<>())
                            .build();
                    restaurant.getMenus().add(newMenu);
                    return newMenu;
                });

        // Create menu item
        MenuItem menuItem = MenuItem.builder()
                .itemId(IdGenerator.generateId("ITEM"))
                .menu(menu)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .image(request.getImage())
                .isAvailable(request.getIsAvailable() != null ? request.getIsAvailable() : true)
                .preparationTime(request.getPreparationTime())
                .build();

        MenuItem savedMenuItem = menuItemRepository.save(menuItem);
        menu.getMenuItems().add(savedMenuItem);

        return mapToMenuItemResponse(savedMenuItem, restaurant.getRestaurantId());
    }

    public MenuItemResponse createMenuItemForRestaurant(String restaurantId, CreateMenuItemRequest request) {
        // Ensure path restaurantId drives creation to avoid mismatch
        request.setRestaurantId(restaurantId);
        return createMenuItem(request);
    }

    public MenuItemResponse getMenuItemById(String itemId) {
        MenuItem menuItem = menuItemRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemId));
        
        String restaurantId = menuItem.getMenu().getRestaurant().getRestaurantId();
        return mapToMenuItemResponse(menuItem, restaurantId);
    }

    public List<MenuItemResponse> getMenuItemsByRestaurantId(String restaurantId) {
        // Validate restaurant exists
        restaurantRepository.findByRestaurantId(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        return menuItemRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(item -> mapToMenuItemResponse(item, restaurantId))
                .collect(Collectors.toList());
    }

    public List<MenuItemResponse> getAvailableMenuItemsByRestaurantId(String restaurantId) {
        // Validate restaurant exists
        restaurantRepository.findByRestaurantId(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        return menuItemRepository.findAvailableItemsByRestaurantId(restaurantId)
                .stream()
                .map(item -> mapToMenuItemResponse(item, restaurantId))
                .collect(Collectors.toList());
    }

    public MenuItemResponse updateMenuItem(String itemId, CreateMenuItemRequest request) {
        MenuItem menuItem = menuItemRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemId));

        // Validate input
        if (request.getName() != null && !request.getName().isBlank()) {
            menuItem.setName(request.getName());
        }
        if (request.getDescription() != null) {
            menuItem.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            menuItem.setPrice(request.getPrice());
        }
        if (request.getImage() != null) {
            menuItem.setImage(request.getImage());
        }
        if (request.getIsAvailable() != null) {
            menuItem.setIsAvailable(request.getIsAvailable());
        }
        if (request.getPreparationTime() != null) {
            menuItem.setPreparationTime(request.getPreparationTime());
        }

        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);
        String restaurantId = updatedMenuItem.getMenu().getRestaurant().getRestaurantId();
        
        return mapToMenuItemResponse(updatedMenuItem, restaurantId);
    }

    public void deleteMenuItem(String itemId) {
        MenuItem menuItem = menuItemRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + itemId));

        menuItemRepository.delete(menuItem);
    }

    public List<MenuItemResponse> searchMenuItems(String query) {
        return menuItemRepository.searchByName(query)
                .stream()
                .map(item -> mapToMenuItemResponse(item, item.getMenu().getRestaurant().getRestaurantId()))
                .collect(Collectors.toList());
    }

    // Helper Methods

    private void validateMenuItemInput(CreateMenuItemRequest request) {
        if (request.getRestaurantId() == null || request.getRestaurantId().isBlank()) {
            throw new InvalidInputException("Restaurant ID cannot be empty");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new InvalidInputException("Menu item name cannot be empty");
        }
        if (request.getPrice() == null || request.getPrice() <= 0) {
            throw new InvalidInputException("Menu item price must be greater than 0");
        }
    }

    private MenuItemResponse mapToMenuItemResponse(MenuItem menuItem, String restaurantId) {
        return MenuItemResponse.builder()
                .itemId(menuItem.getItemId())
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .price(menuItem.getPrice())
                .image(menuItem.getImage())
                .isAvailable(menuItem.getIsAvailable())
                .preparationTime(menuItem.getPreparationTime())
                .restaurantId(restaurantId)
                .build();
    }
}
