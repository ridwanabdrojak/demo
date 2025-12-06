package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class InventoryUpdateRequest {

    private Long itemId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer qty;

    @Pattern(regexp = "^[TW]$", message = "Type must be 'T' (Top Up) or 'W' (Withdrawal)")
    private String type;
}