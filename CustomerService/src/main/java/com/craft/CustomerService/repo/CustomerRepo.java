package com.craft.CustomerService.repo;

import com.craft.CustomerService.model.Customer;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CustomerRepo extends MongoRepository<Customer, String> {
    Optional<Customer> findByEmail(String email);
}
