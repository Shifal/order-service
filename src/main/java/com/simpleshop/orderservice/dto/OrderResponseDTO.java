package com.simpleshop.orderservice.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponseDTO {
    private Long id;
    private String product;
    private int quantity;
    private String customerId;
    private String status;
}
