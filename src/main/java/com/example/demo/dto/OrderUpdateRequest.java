package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class OrderUpdateRequest {

    private Long itemId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer qty;

    @Min(value = 0, message = "Price must be non-negative")
    private Integer price;
}