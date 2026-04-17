package com.fooddelivery.service.payment;

import com.fooddelivery.model.PaymentType;

public interface PaymentGatewayAdapter {
    boolean charge(PaymentType paymentType, double amount, String paymentDetails);
}
