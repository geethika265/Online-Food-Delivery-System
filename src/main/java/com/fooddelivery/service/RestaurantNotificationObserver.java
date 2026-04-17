package com.fooddelivery.service;

import com.fooddelivery.model.FoodOrder;
import org.springframework.stereotype.Component;

@Component
public class RestaurantNotificationObserver implements OrderStatusObserver {

    @Override
    public void onStatusChanged(FoodOrder order) {
        System.out.println("Restaurant notified for order " + order.getId() + " status " + order.getStatus());
    }
}
