package com.craft.customerservice.dto;

import com.craft.customerservice.entity.Customer;

import java.util.List;

public record CustomerOrdersResponse(Customer customer, int totalOrders, List<OrderDto> orders) {
}
