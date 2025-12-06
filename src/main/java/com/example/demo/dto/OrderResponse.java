package com.example.demo.dto;

import com.example.demo.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private String orderNo;
    private Long itemId;
    private String itemName;
    private Integer qty;
    private Integer price;
    private Integer totalPrice;
    private Integer currentStock;

    public OrderResponse(Order order) {
        this.orderNo = order.getOrderNo();
        this.itemId = order.getItemId();
        this.qty = order.getQty();
        this.price = order.getPrice();
        this.totalPrice = order.getQty() * order.getPrice();
    }

    public OrderResponse(Order order, String itemName) {
        this(order);
        this.itemName = itemName;
    }

    public OrderResponse(Order order, String itemName, Integer currentStock) {
        this(order, itemName);
        this.currentStock = currentStock;
    }
}