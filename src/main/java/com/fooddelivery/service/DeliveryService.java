package com.fooddelivery.service;

import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeliveryService {

    private final OrderService orderService;

    public DeliveryService(OrderService orderService) {
        this.orderService = orderService;
    }

    public List<FoodOrder> getAssignedOrders(Long deliveryAgentId) {
        return orderService.getAssignedOrders(deliveryAgentId);
    }

    public FoodOrder markOutForDelivery(Long orderId) {
        return orderService.updateStatus(orderId, OrderStatus.OUT_FOR_DELIVERY);
    }

    public FoodOrder markDelivered(Long orderId) {
        return orderService.updateStatus(orderId, OrderStatus.DELIVERED);
    }
}
