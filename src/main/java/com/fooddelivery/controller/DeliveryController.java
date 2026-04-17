package com.fooddelivery.controller;

import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.service.DeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/api")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/delivery/orders")
    public List<FoodOrder> getAssignedOrders(@RequestParam Long deliveryAgentId) {
        return deliveryService.getAssignedOrders(deliveryAgentId);
    }

    @PutMapping("/orders/{id}/out-for-delivery")
    public ResponseEntity<?> markOutForDelivery(@PathVariable Long id) {
        try {
            FoodOrder order = deliveryService.markOutForDelivery(id);
            if (order == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found");
            }
            return ResponseEntity.ok(order);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PutMapping("/orders/{id}/delivered")
    public ResponseEntity<?> markDelivered(@PathVariable Long id) {
        try {
            FoodOrder order = deliveryService.markDelivered(id);
            if (order == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found");
            }
            return ResponseEntity.ok(order);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
