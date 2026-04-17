package com.fooddelivery.service;

import com.fooddelivery.dto.ReviewRequest;
import com.fooddelivery.model.FoodOrder;
import com.fooddelivery.model.OrderStatus;
import com.fooddelivery.model.Review;
import com.fooddelivery.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderService orderService;

    public ReviewService(ReviewRepository reviewRepository, OrderService orderService) {
        this.reviewRepository = reviewRepository;
        this.orderService = orderService;
    }

    public Review create(ReviewRequest request) {
        FoodOrder order = orderService.getRequiredOrder(request.getOrderId());

        if (!order.getCustomerId().equals(request.getCustomerId())) {
            throw new IllegalArgumentException("Review customer does not match the order");
        }
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Review can only be added for delivered orders");
        }
        reviewRepository.findByOrderId(request.getOrderId()).ifPresent(existing -> {
            throw new IllegalArgumentException("Review already exists for this order");
        });

        Review review = new Review();
        review.setOrderId(request.getOrderId());
        review.setCustomerId(request.getCustomerId());
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        return reviewRepository.save(review);
    }

    public List<Review> getByCustomerId(Long customerId) {
        return reviewRepository.findByCustomerId(customerId);
    }
}
