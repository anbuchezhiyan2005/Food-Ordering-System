package com.foodordering.restaurant.repository;

import com.foodordering.restaurant.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    Optional<MenuItem> findByItemId(String itemId);

    @Query("SELECT mi FROM MenuItem mi WHERE mi.menu.restaurant.restaurantId = :restaurantId AND mi.menu.isActive = true")
    List<MenuItem> findByRestaurantId(@Param("restaurantId") String restaurantId);

    @Query("SELECT mi FROM MenuItem mi WHERE mi.menu.restaurant.restaurantId = :restaurantId AND mi.isAvailable = true AND mi.menu.isActive = true")
    List<MenuItem> findAvailableItemsByRestaurantId(@Param("restaurantId") String restaurantId);

    @Query("SELECT mi FROM MenuItem mi WHERE LOWER(mi.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<MenuItem> searchByName(@Param("query") String query);
}

