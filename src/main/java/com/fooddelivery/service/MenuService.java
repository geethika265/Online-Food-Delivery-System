package com.fooddelivery.service;

import com.fooddelivery.dto.MenuItemRequest;
import com.fooddelivery.model.MenuItem;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.repository.MenuItemRepository;
import com.fooddelivery.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuService(MenuItemRepository menuItemRepository, RestaurantRepository restaurantRepository) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public MenuItem create(MenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId()).orElseThrow(() ->
                new IllegalArgumentException("Restaurant not found"));

        MenuItem menuItem = new MenuItem();
        menuItem.setRestaurantId(restaurant.getId());
        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPrice(request.getPrice());
        menuItem.setAvailable(request.getAvailable() == null || request.getAvailable());
        return menuItemRepository.save(menuItem);
    }

    public MenuItem update(Long id, MenuItemRequest request) {
        MenuItem menuItem = menuItemRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Menu item not found"));
        restaurantRepository.findById(request.getRestaurantId()).orElseThrow(() ->
                new IllegalArgumentException("Restaurant not found"));

        menuItem.setRestaurantId(request.getRestaurantId());
        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPrice(request.getPrice());
        menuItem.setAvailable(request.getAvailable() == null || request.getAvailable());
        return menuItemRepository.save(menuItem);
    }

    public MenuItem getById(Long id) {
        return menuItemRepository.findById(id).orElse(null);
    }

    public List<MenuItem> getAll() {
        return menuItemRepository.findAll();
    }

    public List<MenuItem> getByRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }
}
