package com.fooddelivery.dto;

import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.Payment;

public class OrderResponse {

    private FoodOrder order;
    private Payment payment;

    public OrderResponse(FoodOrder order, Payment payment) {
        this.order = order;
        this.payment = payment;
    }

    public FoodOrder getOrder() {
        return order;
    }

    public void setOrder(FoodOrder order) {
        this.order = order;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }
}
