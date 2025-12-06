package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    // Get all item
    @PostMapping("/list")
    public ResponseEntity<PaginatedResponse<ItemResponse>> getAllItems(
            @Valid @RequestBody PaginationRequest request) {
        PaginatedResponse<ItemResponse> response = itemService.getAllItems(request);
        return ResponseEntity.ok(response);
    }

    // Get all item with stock
    @PostMapping("/list/with-stock")
    public ResponseEntity<PaginatedResponse<ItemWithStockResponse>> getAllItemsWithStock(
            @Valid @RequestBody PaginationRequest request) {
        PaginatedResponse<ItemWithStockResponse> response = itemService.getAllItemsWithStock(request);
        return ResponseEntity.ok(response);
    }

    // Get item by ID
    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getItemById(@PathVariable Long id) {
        return itemService.getItemById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get item by ID with stock
    @GetMapping("/{id}/with-stock")
    public ResponseEntity<ItemWithStockResponse> getItemWithStockById(@PathVariable Long id) {
        return itemService.getItemWithStockById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create item
    @PostMapping
    public ResponseEntity<ItemResponse> createItem(
            @Valid @RequestBody ItemCreateRequest request) {
        ItemResponse created = itemService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Update  item
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemUpdateRequest request) {
        ItemResponse updated = itemService.updateItem(id, request);
        return ResponseEntity.ok(updated);
    }

    // Delete Item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}