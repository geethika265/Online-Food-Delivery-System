package com.fooddelivery.repository;

import com.fooddelivery.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByCustomerId(Long customerId);
    Optional<Review> findByOrderId(Long orderId);
}
