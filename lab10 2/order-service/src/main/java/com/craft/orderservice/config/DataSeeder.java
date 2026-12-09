package com.craft.orderservice.config;

import com.craft.orderservice.entity.Order;
import com.craft.orderservice.repo.OrderRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Inserts sample orders the first time the collection is empty, so the AI has something to read. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final OrderRepo orderRepo;

    public DataSeeder(OrderRepo orderRepo) {
        this.orderRepo = orderRepo;
    }

    @Override
    public void run(String... args) {
        if (orderRepo.count() > 0) {
            return;
        }
        orderRepo.saveAll(List.of(
                // customer 101: 4 orders (most orders)
                new Order(null, 101L, "Laptop", 1, 900.0),
                new Order(null, 101L, "Mouse", 2, 15.5),
                new Order(null, 101L, "Keyboard", 1, 45.0),
                new Order(null, 101L, "Monitor", 1, 220.0),
                // customer 102: 1 order of 29 phones (most items)
                new Order(null, 102L, "Samsung Galaxy", 29, 350.0),
                // customer 103: 2 orders
                new Order(null, 103L, "iPhone", 2, 1000.0),
                new Order(null, 103L, "Charger", 5, 20.0)
        ));
    }
}
