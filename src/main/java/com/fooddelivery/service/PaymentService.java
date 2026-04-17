package com.fooddelivery.service;

import com.fooddelivery.dto.PaymentRequest;
import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.OrderStatus;
import com.fooddelivery.model.Payment;
import com.fooddelivery.model.PaymentStatus;
import com.fooddelivery.repository.PaymentRepository;
import com.fooddelivery.service.payment.PaymentFactory;
import com.fooddelivery.service.payment.PaymentMethod;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final PaymentFactory paymentFactory;

    public PaymentService(PaymentRepository paymentRepository, OrderService orderService, PaymentFactory paymentFactory) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
        this.paymentFactory = paymentFactory;
    }

    public Payment processPayment(PaymentRequest request) {
        FoodOrder order = orderService.getRequiredOrder(request.getOrderId());

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Payment cannot be processed for this order status");
        }

        Payment payment = paymentRepository.findByOrderId(order.getId()).orElseGet(Payment::new);
        payment.setOrderId(order.getId());
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentType(request.getPaymentType());
        payment.setPaymentStatus(PaymentStatus.PENDING);

        PaymentMethod paymentMethod = paymentFactory.createPaymentMethod(request.getPaymentType());
        boolean success = paymentMethod.processPayment(order.getTotalAmount(), request.getPaymentDetails());

        payment.setPaymentStatus(success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        payment.setReferenceId(UUID.randomUUID().toString());
        Payment savedPayment = paymentRepository.save(payment);

        order.setPaymentId(savedPayment.getId());
        orderService.saveAndNotify(order);
        orderService.updateStatus(order.getId(), success ? OrderStatus.CONFIRMED : OrderStatus.PAYMENT_PENDING);
        return savedPayment;
    }

    public Payment getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).orElse(null);
    }
}
