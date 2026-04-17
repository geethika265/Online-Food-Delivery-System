package com.fooddelivery.repository;

import com.fooddelivery.model.FoodOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {
    List<FoodOrder> findByDeliveryAgentId(Long deliveryAgentId);
    List<FoodOrder> findByCustomerId(Long customerId);
}
