package com.craft.aiservice.service;

import com.craft.aiservice.dto.CustomerDto;
import com.craft.aiservice.dto.OrderDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Reads the data from the other services (customers from MySQL via customer-service,
 * orders from MongoDB via order-service) and turns it into plain-text facts for the AI.
 * The totals are computed here in Java, so the AI does not have to do any maths.
 */
@Service
public class DataService {

    private final RestClient restClient;

    public DataService(RestClient.Builder loadBalancedBuilder) {
        this.restClient = loadBalancedBuilder.build();
    }

    public List<OrderDto> allOrders() {
        List<OrderDto> list = restClient.get()
                .uri("http://order-service/orders")
                .retrieve()
                .body(new ParameterizedTypeReference<List<OrderDto>>() {});
        return list == null ? List.of() : list;
    }

    public List<CustomerDto> allCustomers() {
        List<CustomerDto> list = restClient.get()
                .uri("http://customer-service/customers")
                .retrieve()
                .body(new ParameterizedTypeReference<List<CustomerDto>>() {});
        return list == null ? List.of() : list;
    }

    public String buildFacts() {
        List<OrderDto> orders = allOrders();
        Map<Long, String> names = allCustomers().stream()
                .collect(Collectors.toMap(CustomerDto::id, CustomerDto::name, (a, b) -> a));

        Map<Long, List<OrderDto>> byCustomer = orders.stream()
                .collect(Collectors.groupingBy(OrderDto::customerId, TreeMap::new, Collectors.toList()));

        StringBuilder sb = new StringBuilder();
        sb.append("Total orders in the system: ").append(orders.size()).append("\n\n");

        byCustomer.forEach((customerId, list) -> {
            int items = list.stream().mapToInt(OrderDto::quantity).sum();
            double spent = list.stream().mapToDouble(o -> o.quantity() * o.price()).sum();
            sb.append("Customer ").append(customerId)
                    .append(" (").append(names.getOrDefault(customerId, "unknown name")).append(")")
                    .append(" placed ").append(list.size()).append(" order(s), ")
                    .append(items).append(" item(s) in total, total spent ")
                    .append(String.format("%.2f", spent)).append(".\n");
            for (OrderDto o : list) {
                sb.append("  - ordered ").append(o.product())
                        .append(", quantity ").append(o.quantity())
                        .append(", price ").append(o.price()).append("\n");
            }
        });

        byCustomer.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue().stream().mapToInt(OrderDto::quantity).sum()))
                .ifPresent(e -> sb.append("\nThe customer who ordered the most items is customer ")
                        .append(e.getKey()).append(" (")
                        .append(names.getOrDefault(e.getKey(), "unknown name")).append(") with ")
                        .append(e.getValue().stream().mapToInt(OrderDto::quantity).sum())
                        .append(" items.\n"));

        byCustomer.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue().size()))
                .ifPresent(e -> sb.append("The customer with the most separate orders is customer ")
                        .append(e.getKey()).append(" with ").append(e.getValue().size()).append(" orders.\n"));

        return sb.toString();
    }
}
