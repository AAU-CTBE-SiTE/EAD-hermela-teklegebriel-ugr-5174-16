package com.craft.orderservice.repo;

import com.craft.orderservice.entity.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OrderRepo extends MongoRepository<Order, String> {
    List<Order> findByCustomerId(Long customerId);
}
