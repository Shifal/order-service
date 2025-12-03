package com.simpleshop.orderservice.controller;

import com.simpleshop.orderservice.dto.OrderRequestDTO;
import com.simpleshop.orderservice.dto.OrderResponseDTO;
import com.simpleshop.orderservice.response.ApiResponse;
import com.simpleshop.orderservice.service.OrderServiceInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.simpleshop.orderservice.constants.ResponseMessages.*;

@RestController
@RequestMapping("${api.orders.base}")
@RequiredArgsConstructor
public class OrderController {

    private final OrderServiceInterface orderService;

    @GetMapping("/admin/getAllOrders")
    public ResponseEntity<ApiResponse> getAllOrders(@AuthenticationPrincipal Jwt jwt) {
        try {
            if (!orderService.isAdmin(jwt))
                return ResponseEntity.status(403)
                        .body(new ApiResponse(false, FORBIDDEN_ONLY_ADMIN, null));

            List<OrderResponseDTO> orders = orderService.getAllOrders();
            return ResponseEntity.ok(new ApiResponse(true, ALL_ORDERS_FETCHED, orders));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @GetMapping("/getAllOrders")
    public ResponseEntity<ApiResponse> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        try {
            String customerId = orderService.extractCustomerIdFromJwt(jwt);
            List<OrderResponseDTO> orders = orderService.getOrdersByCustomerId(customerId);
            return ResponseEntity.ok(new ApiResponse(true, ORDERS_FETCHED, orders));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @GetMapping("/getOrder/{id}")
    public ResponseEntity<ApiResponse> getOrderById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        try {
            return orderService.getOrderById(id, jwt)
                    .map(o -> ResponseEntity.ok(new ApiResponse(true, ORDER_FETCHED, o)))
                    .orElse(ResponseEntity.status(403)
                            .body(new ApiResponse(false, ORDER_NOT_ALLOWED_OR_NOT_FOUND, null)));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @PostMapping("/place")
    public ResponseEntity<ApiResponse> placeOrder(
            @Valid @RequestBody OrderRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        try {
            OrderResponseDTO created = orderService.createOrder(dto, jwt);
            return ResponseEntity.status(201)
                    .body(new ApiResponse(true, ORDER_CREATED, created));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        try {
            return orderService.updateOrder(id, dto, jwt)
                    .map(o -> ResponseEntity.ok(new ApiResponse(true, ORDER_UPDATED, o)))
                    .orElse(ResponseEntity.status(403)
                            .body(new ApiResponse(false, ORDER_UPDATE_FORBIDDEN_OR_NOT_FOUND, null)));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteOrder(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        try {
            boolean deleted = orderService.deleteOrder(id, jwt);
            if (!deleted)
                return ResponseEntity.status(403)
                        .body(new ApiResponse(false, ORDER_DELETE_FORBIDDEN_OR_NOT_FOUND, null));

            return ResponseEntity.ok(new ApiResponse(true, ORDER_DELETED, null));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse(false, e.getMessage(), null));
        }
    }
}
