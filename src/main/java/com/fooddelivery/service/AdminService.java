package com.fooddelivery.service;

import com.fooddelivery.model.Customer;
import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.Review;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final CustomerService customerService;
    private final OrderService orderService;
    private final ReviewService reviewService;

    public AdminService(CustomerService customerService, OrderService orderService, ReviewService reviewService) {
        this.customerService = customerService;
        this.orderService = orderService;
        this.reviewService = reviewService;
    }

    public List<FoodOrder> getAllOrders() {
        return orderService.getAllOrders();
    }

    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    public List<Review> getCustomerReviews(Long customerId) {
        return reviewService.getByCustomerId(customerId);
    }
}
