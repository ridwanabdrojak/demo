package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.Inventory;
import com.example.demo.entity.Item;
import com.example.demo.repository.InventoryRepository;
import com.example.demo.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public PaginatedResponse<InventoryResponse> getAllInventories(PaginationRequest request) {
        Pageable pageable = request.toPageable();
        Page<Inventory> page = inventoryRepository.findAll(pageable);

        // Get item names in one query (optimization)
        Map<Long, String> itemNames = getItemNamesMap();

        // Convert Entity to Response DTO
        List<InventoryResponse> inventories = page.getContent().stream()
                .map(inv -> {
                    String itemName = itemNames.get(inv.getItemId());
                    return new InventoryResponse(inv, itemName);
                })
                .collect(Collectors.toList());

        return new PaginatedResponse<>(
                inventories,
                page.getTotalElements(),
                page.getTotalPages(),
                request.getPage(),
                page.getSize()
        );
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<InventoryResponse> getInventoriesByType(
            String type, PaginationRequest request) {

        // Validate type
        if (!type.equals("T") && !type.equals("W")) {
            throw new IllegalArgumentException("Type must be 'T' or 'W'");
        }

        Pageable pageable = request.toPageable();
        Page<Inventory> page = inventoryRepository.findByType(type, pageable);

        Map<Long, String> itemNames = getItemNamesMap();

        List<InventoryResponse> inventories = page.getContent().stream()
                .map(inv -> {
                    String itemName = itemNames.get(inv.getItemId());
                    return new InventoryResponse(inv, itemName);
                })
                .collect(Collectors.toList());

        return new PaginatedResponse<>(
                inventories,
                page.getTotalElements(),
                page.getTotalPages(),
                request.getPage(),
                page.getSize()
        );
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<InventoryResponse> getInventoriesByItemId(
            Long itemId, PaginationRequest request) {

        // Validate item exists
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + itemId));

        Pageable pageable = request.toPageable();
        Page<Inventory> page = inventoryRepository.findByItemId(itemId, pageable);

        // Since we already have item, no need to query again
        List<InventoryResponse> inventories = page.getContent().stream()
                .map(inv -> new InventoryResponse(inv, item.getName()))
                .collect(Collectors.toList());

        return new PaginatedResponse<>(
                inventories,
                page.getTotalElements(),
                page.getTotalPages(),
                request.getPage(),
                page.getSize()
        );
    }

    // Helper: Get all item names in one query
    private Map<Long, String> getItemNamesMap() {
        List<Item> items = itemRepository.findAll();
        Map<Long, String> itemNames = new HashMap<>();

        for (Item item : items) {
            itemNames.put(item.getId(), item.getName());
        }

        return itemNames;
    }

    @Transactional(readOnly = true)
    public Optional<InventoryResponse> getInventoryById(Long id) {
        return inventoryRepository.findById(id)
                .map(inv -> {
                    String itemName = itemRepository.findById(inv.getItemId())
                            .map(Item::getName)
                            .orElse(null);
                    return new InventoryResponse(inv, itemName);
                });
    }

    @Transactional
    public InventoryResponse createInventory(InventoryCreateRequest request) {
        // Validate item exists
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + request.getItemId()));

        // Create inventory
        Inventory inventory = new Inventory();
        inventory.setItemId(request.getItemId());
        inventory.setQty(request.getQty());
        inventory.setType(request.getType());

        Inventory saved = inventoryRepository.save(inventory);

        return new InventoryResponse(saved, item.getName());
    }

    @Transactional
    public InventoryResponse updateInventory(Long id, InventoryUpdateRequest request) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found with id: " + id));

        // Update itemId if provided and valid
        if (request.getItemId() != null) {
            if (!itemRepository.existsById(request.getItemId())) {
                throw new RuntimeException("Item not found with id: " + request.getItemId());
            }
            inventory.setItemId(request.getItemId());
        }

        // Update qty if provided
        if (request.getQty() != null) {
            inventory.setQty(request.getQty());
        }

        // Update type if provided
        if (request.getType() != null) {
            inventory.setType(request.getType());
        }

        Inventory updated = inventoryRepository.save(inventory);

        String itemName = itemRepository.findById(updated.getItemId())
                .map(Item::getName)
                .orElse(null);

        return new InventoryResponse(updated, itemName);
    }

    @Transactional
    public void deleteInventory(Long id) {
        if (!inventoryRepository.existsById(id)) {
            throw new RuntimeException("Inventory not found with id: " + id);
        }
        inventoryRepository.deleteById(id);
    }
}