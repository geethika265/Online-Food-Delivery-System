package com.fooddelivery.service.payment;

public class CashOnDelivery implements PaymentMethod {

    @Override
    public boolean processPayment(double amount, String paymentDetails) {
        return amount > 0;
    }
}
