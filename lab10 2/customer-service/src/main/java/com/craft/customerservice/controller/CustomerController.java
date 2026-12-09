package com.craft.customerservice.controller;

import com.craft.customerservice.dto.CustomerOrdersResponse;
import com.craft.customerservice.dto.OrderDto;
import com.craft.customerservice.entity.Customer;
import com.craft.customerservice.service.CustomerService;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final RestClient restClient;

    public CustomerController(CustomerService customerService, RestClient restClient) {
        this.customerService = customerService;
        this.restClient = restClient;
    }

    @PostMapping
    public ResponseEntity<Customer> create(@RequestBody Customer customer) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(customer));
    }

    @GetMapping
    public List<Customer> getAll() {
        return customerService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return customerService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable Long id, @RequestBody Customer customer) {
        return customerService.update(id, customer)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return customerService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // GET /customers/{id}/orders  -> inter-service call to order-service through Eureka
    @GetMapping("/{id}/orders")
    public ResponseEntity<CustomerOrdersResponse> getCustomerOrders(@PathVariable Long id) {
        Customer customer = customerService.getById(id).orElse(null);
        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        List<OrderDto> orders;
        try {
            orders = this.restClient.get()
                    .uri("http://order-service/orders/customer/" + id)   // full URL, service name instead of host:port
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<OrderDto>>() {});
        } catch (RestClientException e) {
            // order-service is down or not registered in Eureka
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
        if (orders == null) {
            orders = List.of();
        }
        return ResponseEntity.ok(new CustomerOrdersResponse(customer, orders.size(), orders));
    }
}
