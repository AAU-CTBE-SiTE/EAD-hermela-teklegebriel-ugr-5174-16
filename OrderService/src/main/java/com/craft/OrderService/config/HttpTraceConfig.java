package com.craft.OrderService.config;

import org.springframework.boot.actuate.web.exchanges.HttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Boot 3 no longer records HTTP exchanges by default.
 * This bean enables /actuator/httpexchanges (the "HTTP Traces" tab in Admin).
 */
@Configuration
public class HttpTraceConfig {

    @Bean
    public HttpExchangeRepository httpExchangeRepository() {
        return new InMemoryHttpExchangeRepository();
    }
}
