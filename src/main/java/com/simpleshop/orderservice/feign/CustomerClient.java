package com.simpleshop.orderservice.feign;

import com.simpleshop.orderservice.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "customer-service", url = "${api.customer.base}", configuration = FeignClientConfig.class)
public interface CustomerClient {

    @GetMapping("/{customerId}")
    Map<String, Object> getByCustomerId(@PathVariable("customerId") String customerId);

    @GetMapping("/by-keycloak/{keycloakId}")
    Map<String, Object> getByKeycloakId(@PathVariable("keycloakId") String keycloakId);
}
