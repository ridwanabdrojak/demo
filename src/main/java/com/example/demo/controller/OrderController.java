package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/list")
    public ResponseEntity<PaginatedResponse<OrderResponse>> getAllOrders(
            @Valid @RequestBody PaginationRequest request) {
        PaginatedResponse<OrderResponse> response = orderService.getAllOrders(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/list/item/{itemId}")
    public ResponseEntity<PaginatedResponse<OrderResponse>> getOrdersByItemId(
            @PathVariable Long itemId,
            @Valid @RequestBody PaginationRequest request) {
        PaginatedResponse<OrderResponse> response = orderService.getOrdersByItemId(itemId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderNo}")
    public ResponseEntity<OrderResponse> getOrderByOrderNo(@PathVariable String orderNo) {
        return orderService.getOrderByOrderNo(orderNo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderCreateRequest request) {
        OrderResponse created = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{orderNo}")
    public ResponseEntity<OrderResponse> updateOrder(
            @PathVariable String orderNo,
            @Valid @RequestBody OrderUpdateRequest request) {
        OrderResponse updated = orderService.updateOrder(orderNo, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{orderNo}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String orderNo) {
        orderService.deleteOrder(orderNo);
        return ResponseEntity.noContent().build();
    }
}