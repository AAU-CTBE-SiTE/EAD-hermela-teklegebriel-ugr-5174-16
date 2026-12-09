package com.craft.customerservice.dto;

/** Shape of the order JSON returned by order-service. */
public record OrderDto(String id, Long customerId, String product, int quantity, double price) {
}
