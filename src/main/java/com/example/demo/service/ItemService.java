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
public class ItemService {

    private final ItemRepository itemRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public PaginatedResponse<ItemResponse> getAllItems(PaginationRequest request) {
        Pageable pageable = request.toPageable();
        Page<Item> page = itemRepository.findAll(pageable);

        List<ItemResponse> items = page.getContent().stream()
                .map(ItemResponse::new)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(
                items,
                page.getTotalElements(),
                page.getTotalPages(),
                request.getPage(),
                page.getSize()
        );
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ItemWithStockResponse> getAllItemsWithStock(PaginationRequest request) {
        Pageable pageable = request.toPageable();
        Page<Item> page = itemRepository.findAll(pageable);

        Map<Long, Integer> stockMap = getStockMap();

        List<ItemWithStockResponse> items = page.getContent().stream()
                .map(item -> new ItemWithStockResponse(
                        item.getId(),
                        item.getName(),
                        item.getPrice(),
                        stockMap.getOrDefault(item.getId(), 0)
                ))
                .collect(Collectors.toList());

        return new PaginatedResponse<>(
                items,
                page.getTotalElements(),
                page.getTotalPages(),
                request.getPage(),
                page.getSize()
        );
    }

    private Map<Long, Integer> getStockMap() {
        List<Map<String, Object>> stocks = itemRepository.getAllStocks();
        Map<Long, Integer> stockMap = new HashMap<>();

        for (Map<String, Object> stock : stocks) {
            Long itemId = ((Number) stock.get("item_id")).longValue();
            Integer quantity = ((Number) stock.get("stock")).intValue();
            stockMap.put(itemId, quantity);
        }

        return stockMap;
    }

    @Transactional(readOnly = true)
    public Optional<ItemResponse> getItemById(Long id) {
        return itemRepository.findById(id)
                .map(ItemResponse::new);
    }

    @Transactional(readOnly = true)
    public Optional<ItemWithStockResponse> getItemWithStockById(Long id) {
        return itemRepository.findById(id)
                .map(item -> {
                    Integer stock = itemRepository.getStockByItemId(item.getId());
                    return new ItemWithStockResponse(
                            item.getId(),
                            item.getName(),
                            item.getPrice(),
                            stock != null ? stock : 0
                    );
                });
    }

    @Transactional
    public ItemResponse createItem(ItemCreateRequest request) {
        // 1. Create item
        Item item = new Item();
        item.setName(request.getName());
        item.setPrice(request.getPrice());
        Item saved = itemRepository.save(item);

        // 2. Create initial inventory if initialStock is provided
        if (request.getInitialStock() != null && request.getInitialStock() > 0) {
            Inventory inventory = new Inventory();
            inventory.setItemId(saved.getId());
            inventory.setQty(request.getInitialStock());
            inventory.setType("T"); // Top Up
            inventoryRepository.save(inventory);
        }

        return new ItemResponse(saved);
    }

    @Transactional
    public ItemResponse updateItem(Long id, ItemUpdateRequest request) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            item.setName(request.getName());
        }
        if (request.getPrice() != null) {
            item.setPrice(request.getPrice());
        }

        Item updated = itemRepository.save(item);
        return new ItemResponse(updated);
    }

    @Transactional
    public void deleteItem(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new RuntimeException("Item not found with id: " + id);
        }
        itemRepository.deleteById(id);
    }
}