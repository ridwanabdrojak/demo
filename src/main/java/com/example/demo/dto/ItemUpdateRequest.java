package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ItemUpdateRequest {

    private String name;

    @Min(value = 0, message = "Item price must be non-negative")
    private Integer price;
}