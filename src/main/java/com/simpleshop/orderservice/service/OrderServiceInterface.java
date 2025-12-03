package com.simpleshop.orderservice.service;

import com.simpleshop.orderservice.dto.OrderRequestDTO;
import com.simpleshop.orderservice.dto.OrderResponseDTO;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Optional;

public interface OrderServiceInterface {

    List<OrderResponseDTO> getAllOrders();

    List<OrderResponseDTO> getOrdersByCustomerId(String customerId);

    Optional<OrderResponseDTO> getOrderById(Long id, Jwt jwt);

    OrderResponseDTO createOrder(OrderRequestDTO dto, Jwt jwt);

    Optional<OrderResponseDTO> updateOrder(Long id, OrderRequestDTO dto, Jwt jwt);

    boolean deleteOrder(Long id, Jwt jwt);

    String extractCustomerIdFromJwt(Jwt jwt);

    boolean isAdmin(Jwt jwt);
}
