package com.fooddelivery.service;

import com.fooddelivery.dto.PlaceOrderRequest;
import com.fooddelivery.model.Customer;
import com.fooddelivery.model.DeliveryAgent;
import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.MenuItem;
import com.fooddelivery.model.OrderStatus;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.repository.CustomerRepository;
import com.fooddelivery.repository.DeliveryAgentRepository;
import com.fooddelivery.repository.FoodOrderRepository;
import com.fooddelivery.repository.MenuItemRepository;
import com.fooddelivery.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final FoodOrderRepository foodOrderRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final MenuItemRepository menuItemRepository;
    private final List<OrderStatusObserver> observers;

    public OrderService(FoodOrderRepository foodOrderRepository,
                        CustomerRepository customerRepository,
                        RestaurantRepository restaurantRepository,
                        DeliveryAgentRepository deliveryAgentRepository,
                        MenuItemRepository menuItemRepository,
                        List<OrderStatusObserver> observers) {
        this.foodOrderRepository = foodOrderRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.deliveryAgentRepository = deliveryAgentRepository;
        this.menuItemRepository = menuItemRepository;
        this.observers = observers;
    }

    public FoodOrder placeOrder(PlaceOrderRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId()).orElseThrow(() ->
                new IllegalArgumentException("Customer not found"));
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId()).orElseThrow(() ->
                new IllegalArgumentException("Restaurant not found"));
        MenuItem menuItem = menuItemRepository.findById(request.getMenuItemId()).orElseThrow(() ->
                new IllegalArgumentException("Menu item not found"));

        if (!restaurant.getId().equals(menuItem.getRestaurantId())) {
            throw new IllegalArgumentException("Menu item does not belong to the selected restaurant");
        }
        if (menuItem.getAvailable() == null || !menuItem.getAvailable()) {
            throw new IllegalArgumentException("Menu item is not available");
        }

        Long deliveryAgentId = request.getDeliveryAgentId();
        if (deliveryAgentId != null) {
            DeliveryAgent deliveryAgent = deliveryAgentRepository.findById(deliveryAgentId).orElseThrow(() ->
                    new IllegalArgumentException("Delivery agent not found"));
            deliveryAgentId = deliveryAgent.getId();
        }

        FoodOrder order = new FoodOrder();
        order.setCustomerId(customer.getId());
        order.setRestaurantId(restaurant.getId());
        order.setDeliveryAgentId(deliveryAgentId);
        order.setMenuItemId(menuItem.getId());
        order.setItem(menuItem.getName());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(menuItem.getPrice() * request.getQuantity());
        order.setStatus(OrderStatus.PLACED);
        return saveAndNotify(order);
    }

    public FoodOrder getOrderById(Long id) {
        return foodOrderRepository.findById(id).orElse(null);
    }

    public FoodOrder getRequiredOrder(Long id) {
        return foodOrderRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Order not found"));
    }

    public List<FoodOrder> getAllOrders() {
        return foodOrderRepository.findAll();
    }

    public List<FoodOrder> getOrdersByCustomerId(Long customerId) {
        return foodOrderRepository.findByCustomerId(customerId);
    }

    public FoodOrder updateStatus(Long id, OrderStatus status) {
        FoodOrder order = getOrderById(id);
        if (order == null) {
            return null;
        }
        validateStatusTransition(order, status);
        order.setStatus(status);
        return saveAndNotify(order);
    }

    public FoodOrder cancelOrder(Long id) {
        FoodOrder order = getRequiredOrder(id);
        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Delivered orders cannot be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return saveAndNotify(order);
    }

    public List<FoodOrder> getAssignedOrders(Long deliveryAgentId) {
        return foodOrderRepository.findByDeliveryAgentId(deliveryAgentId);
    }

    public FoodOrder saveAndNotify(FoodOrder order) {
        FoodOrder savedOrder = foodOrderRepository.save(order);
        for (OrderStatusObserver observer : observers) {
            observer.onStatusChanged(savedOrder);
        }
        return savedOrder;
    }

    private void validateStatusTransition(FoodOrder order, OrderStatus nextStatus) {
        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Order is already closed");
        }

        if (nextStatus == OrderStatus.PREPARING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException("Order must be confirmed before preparing");
        }
        if (nextStatus == OrderStatus.READY && order.getStatus() != OrderStatus.PREPARING) {
            throw new IllegalArgumentException("Order must be preparing before it is marked ready");
        }
        if (nextStatus == OrderStatus.OUT_FOR_DELIVERY && order.getStatus() != OrderStatus.READY) {
            throw new IllegalArgumentException("Order must be ready before delivery starts");
        }
        if (nextStatus == OrderStatus.DELIVERED && order.getStatus() != OrderStatus.OUT_FOR_DELIVERY) {
            throw new IllegalArgumentException("Order must be out for delivery before it can be delivered");
        }
    }
}
