package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ItemCreateRequest {

    @NotBlank(message = "Item name is required")
    private String name;

    @NotNull(message = "Item price is required")
    @Min(value = 0, message = "Item price must be non-negative")
    private Integer price;

    @Min(value = 0, message = "Initial stock must be non-negative")
    private Integer initialStock;
}