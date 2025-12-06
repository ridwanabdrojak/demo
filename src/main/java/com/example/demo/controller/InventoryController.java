package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    // Get all inventories
    @PostMapping("/list")
    public ResponseEntity<PaginatedResponse<InventoryResponse>> getAllInventories(
            @Valid @RequestBody PaginationRequest request) {
        PaginatedResponse<InventoryResponse> response = inventoryService.getAllInventories(request);
        return ResponseEntity.ok(response);
    }

    // Get inventories by type (T = Top Up, W = Withdrawal)
    @PostMapping("/list/type/{type}")
    public ResponseEntity<PaginatedResponse<InventoryResponse>> getInventoriesByType(
            @PathVariable String type,
            @Valid @RequestBody PaginationRequest request) {
        PaginatedResponse<InventoryResponse> response = inventoryService.getInventoriesByType(type, request);
        return ResponseEntity.ok(response);
    }

    // Get inventories by item ID
    @PostMapping("/list/item/{itemId}")
    public ResponseEntity<PaginatedResponse<InventoryResponse>> getInventoriesByItemId(
            @PathVariable Long itemId,
            @Valid @RequestBody PaginationRequest request) {
        PaginatedResponse<InventoryResponse> response = inventoryService.getInventoriesByItemId(itemId, request);
        return ResponseEntity.ok(response);
    }

    // Get Inventory by ID
    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponse> getInventoryById(@PathVariable Long id) {
        return inventoryService.getInventoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create inventory (Top Up or Withdrawal)
    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(
            @Valid @RequestBody InventoryCreateRequest request) {
        InventoryResponse created = inventoryService.createInventory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Update inventory
    @PutMapping("/{id}")
    public ResponseEntity<InventoryResponse> updateInventory(
            @PathVariable Long id,
            @Valid @RequestBody InventoryUpdateRequest request) {
        InventoryResponse updated = inventoryService.updateInventory(id, request);
        return ResponseEntity.ok(updated);
    }

    // Delete inventory
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventory(@PathVariable Long id) {
        inventoryService.deleteInventory(id);
        return ResponseEntity.noContent().build();
    }
}