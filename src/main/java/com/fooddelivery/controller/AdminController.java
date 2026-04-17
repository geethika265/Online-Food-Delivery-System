package com.fooddelivery.controller;

import com.fooddelivery.model.Customer;
import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.Review;
import com.fooddelivery.service.AdminService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/orders")
    public List<FoodOrder> getAllOrders() {
        return adminService.getAllOrders();
    }

    @GetMapping("/customers")
    public List<Customer> getAllCustomers() {
        return adminService.getAllCustomers();
    }

    @GetMapping("/customers/{customerId}/reviews")
    public List<Review> getCustomerReviews(@PathVariable Long customerId) {
        return adminService.getCustomerReviews(customerId);
    }
}
