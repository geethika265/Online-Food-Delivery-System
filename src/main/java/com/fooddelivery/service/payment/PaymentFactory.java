package com.fooddelivery.service.payment;

import com.fooddelivery.model.PaymentType;
import org.springframework.stereotype.Component;

@Component
public class PaymentFactory {

    private final PaymentGatewayAdapter paymentGatewayAdapter;

    public PaymentFactory(PaymentGatewayAdapter paymentGatewayAdapter) {
        this.paymentGatewayAdapter = paymentGatewayAdapter;
    }

    public PaymentMethod createPaymentMethod(PaymentType paymentType) {
        return switch (paymentType) {
            case CARD -> new CardPayment(paymentGatewayAdapter);
            case UPI -> new UpiPayment(paymentGatewayAdapter);
            case COD -> new CashOnDelivery();
        };
    }
}
