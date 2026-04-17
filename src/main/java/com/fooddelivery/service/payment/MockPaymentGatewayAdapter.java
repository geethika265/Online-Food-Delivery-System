package com.fooddelivery.service.payment;

import com.fooddelivery.model.PaymentType;
import org.springframework.stereotype.Component;

@Component
public class MockPaymentGatewayAdapter implements PaymentGatewayAdapter {

    @Override
    public boolean charge(PaymentType paymentType, double amount, String paymentDetails) {
        if (paymentType == PaymentType.COD) {
            return true;
        }
        return paymentDetails != null && !paymentDetails.isBlank() && amount > 0;
    }
}
