package com.fooddelivery.service;

import com.fooddelivery.dto.CustomerRegistrationRequest;
import com.fooddelivery.model.Customer;
import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.UserRole;
import com.fooddelivery.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserAccountService userAccountService;
    private final OrderService orderService;

    public CustomerService(CustomerRepository customerRepository,
                           UserAccountService userAccountService,
                           OrderService orderService) {
        this.customerRepository = customerRepository;
        this.userAccountService = userAccountService;
        this.orderService = orderService;
    }

    public Customer register(CustomerRegistrationRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        Customer savedCustomer = customerRepository.save(customer);
        userAccountService.register(
                request.getUsername(),
                request.getPassword(),
                UserRole.CUSTOMER,
                savedCustomer.getId()
        );
        return savedCustomer;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public List<FoodOrder> getCustomerOrders(Long customerId) {
        customerRepository.findById(customerId).orElseThrow(() ->
                new IllegalArgumentException("Customer not found"));
        return orderService.getOrdersByCustomerId(customerId);
    }
}
