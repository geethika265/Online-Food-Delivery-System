package com.fooddelivery.config;

import com.fooddelivery.model.DeliveryAgent;
import com.fooddelivery.model.MenuItem;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.UserRole;
import com.fooddelivery.repository.MenuItemRepository;
import com.fooddelivery.repository.DeliveryAgentRepository;
import com.fooddelivery.repository.RestaurantRepository;
import com.fooddelivery.service.UserAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner loadDemoData(RestaurantRepository restaurantRepository,
                                          DeliveryAgentRepository deliveryAgentRepository,
                                          MenuItemRepository menuItemRepository,
                                          UserAccountService userAccountService) {
        return args -> {
            Restaurant restaurant;
            if (restaurantRepository.count() == 0) {
                restaurant = new Restaurant();
                restaurant.setName("Demo Restaurant");
                restaurant.setLocation("Bengaluru");
                restaurant = restaurantRepository.save(restaurant);
            } else {
                restaurant = restaurantRepository.findAll().get(0);
            }

            DeliveryAgent agent;
            if (deliveryAgentRepository.count() == 0) {
                agent = new DeliveryAgent();
                agent.setName("Demo Delivery Agent");
                agent.setPhone("9999999999");
                agent = deliveryAgentRepository.save(agent);
            } else {
                agent = deliveryAgentRepository.findAll().get(0);
            }

            if (menuItemRepository.count() == 0) {
                MenuItem pizza = new MenuItem();
                pizza.setRestaurantId(restaurant.getId());
                pizza.setName("Pizza");
                pizza.setDescription("Farm fresh pizza");
                pizza.setPrice(249.0);
                pizza.setAvailable(true);
                menuItemRepository.save(pizza);

                MenuItem burger = new MenuItem();
                burger.setRestaurantId(restaurant.getId());
                burger.setName("Burger");
                burger.setDescription("Veg burger");
                burger.setPrice(149.0);
                burger.setAvailable(true);
                menuItemRepository.save(burger);
            }

            ensureAccount(userAccountService, "restaurant1", "restaurant123", UserRole.RESTAURANT, restaurant.getId());
            ensureAccount(userAccountService, "agent1", "agent123", UserRole.DELIVERY_AGENT, agent.getId());
            ensureAccount(userAccountService, "admin", "admin123", UserRole.ADMIN, 0L);
        };
    }

    private void ensureAccount(UserAccountService userAccountService,
                               String username,
                               String password,
                               UserRole role,
                               Long linkedEntityId) {
        try {
            userAccountService.register(username, password, role, linkedEntityId);
        } catch (IllegalArgumentException ignored) {
            // Keep startup idempotent when demo data already exists.
        }
    }
}
