package com.fooddelivery.service;

import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.OrderStatus;
import org.springframework.stereotype.Service;

@Service
public class RestaurantService {

    private final OrderService orderService;

    public RestaurantService(OrderService orderService) {
        this.orderService = orderService;
    }

    public FoodOrder markPreparing(Long orderId) {
        return orderService.updateStatus(orderId, OrderStatus.PREPARING);
    }

    public FoodOrder markReady(Long orderId) {
        return orderService.updateStatus(orderId, OrderStatus.READY);
    }
}
