package com.craft.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderDto(String id, Long customerId, String product, int quantity, double price) {
}
