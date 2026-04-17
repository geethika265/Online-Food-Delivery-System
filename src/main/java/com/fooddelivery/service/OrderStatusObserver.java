package com.fooddelivery.service;

import com.fooddelivery.model.FoodOrder;

public interface OrderStatusObserver {
    void onStatusChanged(FoodOrder order);
}
