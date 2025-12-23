package com.foodordering.restaurant.repository;

import com.foodordering.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    Optional<Restaurant> findByRestaurantId(String restaurantId);
    
    List<Restaurant> findByIsActiveTrue();

    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) AND r.isActive = true")
    List<Restaurant> searchByName(@Param("query") String query);

    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.address) LIKE LOWER(CONCAT('%', :query, '%')) AND r.isActive = true")
    List<Restaurant> searchByAddress(@Param("query") String query);

    @Query("SELECT r FROM Restaurant r WHERE r.rating >= :minRating AND r.isActive = true ORDER BY r.rating DESC")
    List<Restaurant> findByMinimumRating(@Param("minRating") Double minRating);
}
