package com.craft.orderservice.service;

import com.craft.orderservice.entity.Order;
import com.craft.orderservice.repo.OrderRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepo orderRepo;

    public OrderService(OrderRepo orderRepo) {
        this.orderRepo = orderRepo;
    }

    public Order create(Order order) {
        order.setId(null);
        return orderRepo.save(order);
    }

    public List<Order> getAll() {
        return orderRepo.findAll();
    }

    public Optional<Order> getById(String id) {
        return orderRepo.findById(id);
    }

    public Optional<Order> update(String id, Order updated) {
        return orderRepo.findById(id).map(existing -> {
            existing.setCustomerId(updated.getCustomerId());
            existing.setProduct(updated.getProduct());
            existing.setQuantity(updated.getQuantity());
            existing.setPrice(updated.getPrice());
            return orderRepo.save(existing);
        });
    }

    public boolean delete(String id) {
        if (!orderRepo.existsById(id)) {
            return false;
        }
        orderRepo.deleteById(id);
        return true;
    }

    public List<Order> getByCustomerId(Long customerId) {
        return orderRepo.findByCustomerId(customerId);
    }
}
