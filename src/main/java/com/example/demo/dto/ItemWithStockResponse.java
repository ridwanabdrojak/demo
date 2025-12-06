package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemWithStockResponse {
    private Long id;
    private String name;
    private Integer price;
    private Integer stock;
}