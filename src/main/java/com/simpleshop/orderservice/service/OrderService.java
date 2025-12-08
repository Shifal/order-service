package com.simpleshop.orderservice.service;

import com.simpleshop.orderservice.dto.OrderRequestDTO;
import com.simpleshop.orderservice.dto.OrderResponseDTO;
import com.simpleshop.orderservice.entity.Order;
import com.simpleshop.orderservice.feign.CustomerClient;
import com.simpleshop.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderServiceInterface {

    private final OrderRepository orderRepository;
    private final CustomerClient customerClient;

    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<OrderResponseDTO> getOrdersByCustomerId(String customerId) {
        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<OrderResponseDTO> getOrderById(Long id, Jwt jwt) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) return Optional.empty();

        Order order = orderOpt.get();
        String requesterId = extractCustomerIdFromJwt(jwt);

        if (!isAdmin(jwt) && !order.getCustomerId().equals(requesterId)) return Optional.empty();
        return Optional.of(toDTO(order));
    }

    public OrderResponseDTO createOrder(OrderRequestDTO dto, Jwt jwt) {
        String customerId = extractCustomerIdFromJwt(jwt);

        Order order = Order.builder()
                .product(dto.getProduct())
                .quantity(dto.getQuantity())
                .status("PLACED")
                .customerId(customerId)
                .build();

        Order saved = orderRepository.save(order);
        return toDTO(saved);
    }

    public Optional<OrderResponseDTO> updateOrder(Long id, OrderRequestDTO dto, Jwt jwt) {
        String requesterId = extractCustomerIdFromJwt(jwt);

        return orderRepository.findById(id)
                .filter(order -> isAdmin(jwt) || order.getCustomerId().equals(requesterId))
                .map(order -> {
                    order.setProduct(dto.getProduct());
                    order.setQuantity(dto.getQuantity());
                    order.setStatus("UPDATED");
                    orderRepository.save(order);
                    return toDTO(order);
                });
    }

    public boolean deleteOrder(Long id, Jwt jwt) {
        String requesterId = extractCustomerIdFromJwt(jwt);
        Optional<Order> orderOpt = orderRepository.findById(id);

        if (orderOpt.isEmpty()) return false;
        Order order = orderOpt.get();

        if (!isAdmin(jwt) && !order.getCustomerId().equals(requesterId)) return false;
        orderRepository.delete(order);
        return true;
    }

    // Helper Methods

    private OrderResponseDTO toDTO(Order o) {
        return OrderResponseDTO.builder()
                .id(o.getId())
                .product(o.getProduct())
                .quantity(o.getQuantity())
                .customerId(o.getCustomerId())
                .status(o.getStatus())
                .build();
    }

// Extracts customerId from JWT using Keycloak ID.

    public String extractCustomerIdFromJwt(Jwt jwt) {
        if (jwt == null) throw new RuntimeException("JWT token is null");

        String keycloakId = jwt.getSubject();
        if (keycloakId == null || keycloakId.isEmpty())
            throw new RuntimeException("JWT subject (keycloakId) is missing");

        Map<String, Object> wrapper = customerClient.getByKeycloakId(keycloakId);
        if (wrapper == null || wrapper.isEmpty())
            throw new RuntimeException("Customer not found for keycloakId :" + keycloakId);

        Object dataObj = wrapper.get("data");
        if (!(dataObj instanceof Map<?, ?> data)) throw new RuntimeException("Invalid customer response");

        Object customerId = data.get("customerId");
        if (customerId == null) throw new RuntimeException("CustomerId missing in response");

        return String.valueOf(customerId);
    }

    public boolean isAdmin(Jwt jwt) {
        if (jwt == null) return false;

        Object ra = jwt.getClaims().get("realm_access");
        if (ra instanceof Map<?, ?> map) {
            Object roles = map.get("roles");
            if (roles instanceof Iterable<?> iterable) {
                for (Object r : iterable)
                    if ("ADMIN".equalsIgnoreCase(r.toString())) return true;
            }
        }
        return false;
    }
}
