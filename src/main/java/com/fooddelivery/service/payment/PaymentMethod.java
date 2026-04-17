package com.fooddelivery.service.payment;

public interface PaymentMethod {
    boolean processPayment(double amount, String paymentDetails);
}
