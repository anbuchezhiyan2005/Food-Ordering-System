package com.foodordering.restaurant.controller;

import com.foodordering.restaurant.dto.CreateMenuItemRequest;
import com.foodordering.restaurant.dto.MenuItemResponse;
import com.foodordering.restaurant.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    @PostMapping
    public ResponseEntity<MenuItemResponse> createMenuItem(@RequestBody CreateMenuItemRequest request) {
        MenuItemResponse menuItem = menuItemService.createMenuItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItem);
    }

    @GetMapping("/{itemId}")
    public ResponseEntity<MenuItemResponse> getMenuItemById(@PathVariable String itemId) {
        MenuItemResponse menuItem = menuItemService.getMenuItemById(itemId);
        return ResponseEntity.ok(menuItem);
    }

    @GetMapping
    public ResponseEntity<List<MenuItemResponse>> getMenuItems(
            @RequestParam(required = false) String restaurantId,
            @RequestParam(required = false) boolean availableOnly) {
        
        if (restaurantId != null && !restaurantId.isBlank()) {
            if (availableOnly) {
                List<MenuItemResponse> items = menuItemService.getAvailableMenuItemsByRestaurantId(restaurantId);
                return ResponseEntity.ok(items);
            } else {
                List<MenuItemResponse> items = menuItemService.getMenuItemsByRestaurantId(restaurantId);
                return ResponseEntity.ok(items);
            }
        }
        
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{itemId}")
    public ResponseEntity<MenuItemResponse> updateMenuItem(
            @PathVariable String itemId,
            @RequestBody CreateMenuItemRequest request) {
        MenuItemResponse menuItem = menuItemService.updateMenuItem(itemId, request);
        return ResponseEntity.ok(menuItem);
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable String itemId) {
        menuItemService.deleteMenuItem(itemId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<MenuItemResponse>> searchMenuItems(@RequestParam String query) {
        List<MenuItemResponse> items = menuItemService.searchMenuItems(query);
        return ResponseEntity.ok(items);
    }
}
