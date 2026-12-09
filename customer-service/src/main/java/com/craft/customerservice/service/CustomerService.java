package com.craft.customerservice.service;

import com.craft.customerservice.entity.Customer;
import com.craft.customerservice.repo.CustomerRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepo customerRepo;

    public CustomerService(CustomerRepo customerRepo) {
        this.customerRepo = customerRepo;
    }

    public Customer create(Customer customer) {
        customer.setId(null); // let MySQL generate the id
        return customerRepo.save(customer);
    }

    public List<Customer> getAll() {
        return customerRepo.findAll();
    }

    public Optional<Customer> getById(Long id) {
        return customerRepo.findById(id);
    }

    public Optional<Customer> update(Long id, Customer updated) {
        return customerRepo.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setEmail(updated.getEmail());
            return customerRepo.save(existing);
        });
    }

    public boolean delete(Long id) {
        if (!customerRepo.existsById(id)) {
            return false;
        }
        customerRepo.deleteById(id);
        return true;
    }
}
