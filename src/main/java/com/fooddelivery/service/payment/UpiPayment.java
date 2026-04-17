package com.fooddelivery.service.payment;

import com.fooddelivery.model.PaymentType;

public class UpiPayment implements PaymentMethod {

    private final PaymentGatewayAdapter paymentGatewayAdapter;

    public UpiPayment(PaymentGatewayAdapter paymentGatewayAdapter) {
        this.paymentGatewayAdapter = paymentGatewayAdapter;
    }

    @Override
    public boolean processPayment(double amount, String paymentDetails) {
        return paymentGatewayAdapter.charge(PaymentType.UPI, amount, paymentDetails);
    }
}
