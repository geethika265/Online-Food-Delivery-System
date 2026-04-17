package com.fooddelivery.service.payment;

import com.fooddelivery.model.PaymentType;

public class CardPayment implements PaymentMethod {

    private final PaymentGatewayAdapter paymentGatewayAdapter;

    public CardPayment(PaymentGatewayAdapter paymentGatewayAdapter) {
        this.paymentGatewayAdapter = paymentGatewayAdapter;
    }

    @Override
    public boolean processPayment(double amount, String paymentDetails) {
        return paymentGatewayAdapter.charge(PaymentType.CARD, amount, paymentDetails);
    }
}
