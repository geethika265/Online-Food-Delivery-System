package com.fooddelivery.service;

import com.fooddelivery.model.FoodOrder;
import org.springframework.stereotype.Component;

@Component
public class DeliveryNotificationObserver implements OrderStatusObserver {

    @Override
    public void onStatusChanged(FoodOrder order) {
        System.out.println("Delivery agent notified for order " + order.getId() + " status " + order.getStatus());
    }
}
