package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.Inventory;
import com.example.demo.entity.Order;
import com.example.demo.entity.Item;
import com.example.demo.repository.InventoryRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public PaginatedResponse<OrderResponse> getAllOrders(PaginationRequest request) {
        Pageable pageable = request.toPageable(Sort.by("orderNo").ascending());
        Page<Order> page = orderRepository.findAll(pageable);

        // Get item names and stocks in bulk
        Map<Long, String> itemNames = getItemNamesMap();
        Map<Long, Integer> itemStocks = getItemStocksMap();

        List<OrderResponse> orders = page.getContent().stream()
                .map(order -> {
                    String itemName = itemNames.get(order.getItemId());
                    Integer currentStock = itemStocks.getOrDefault(order.getItemId(), 0);
                    return new OrderResponse(order, itemName, currentStock);
                })
                .collect(Collectors.toList());

        return new PaginatedResponse<>(
                orders,
                page.getTotalElements(),
                page.getTotalPages(),
                request.getPage(),
                page.getSize()
        );
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<OrderResponse> getOrdersByItemId(
            Long itemId, PaginationRequest request) {

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + itemId));

        Pageable pageable = request.toPageable(Sort.by("orderNo").ascending());
        Page<Order> page = orderRepository.findByItemId(itemId, pageable);

        // Get current stock for this item
        Integer currentStock = itemRepository.getStockByItemId(itemId);
        if (currentStock == null) {
            currentStock = 0;
        }

        final Integer stock = currentStock;
        List<OrderResponse> orders = page.getContent().stream()
                .map(order -> new OrderResponse(order, item.getName(), stock))
                .collect(Collectors.toList());

        return new PaginatedResponse<>(
                orders,
                page.getTotalElements(),
                page.getTotalPages(),
                request.getPage(),
                page.getSize()
        );
    }

    private Map<Long, String> getItemNamesMap() {
        List<Item> items = itemRepository.findAll();
        Map<Long, String> itemNames = new HashMap<>();

        for (Item item : items) {
            itemNames.put(item.getId(), item.getName());
        }

        return itemNames;
    }

    private Map<Long, Integer> getItemStocksMap() {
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
    public Optional<OrderResponse> getOrderByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo)
                .map(order -> {
                    String itemName = itemRepository.findById(order.getItemId())
                            .map(Item::getName)
                            .orElse(null);

                    Integer currentStock = itemRepository.getStockByItemId(order.getItemId());
                    if (currentStock == null) {
                        currentStock = 0;
                    }

                    return new OrderResponse(order, itemName, currentStock);
                });
    }

    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        // 1. Validate order number is unique
        if (orderRepository.existsByOrderNo(request.getOrderNo())) {
            throw new IllegalArgumentException("Order number already exists: " + request.getOrderNo());
        }

        // 2. Validate item exists
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + request.getItemId()));

        // 3. Check stock availability BEFORE withdrawal
        Integer currentStock = itemRepository.getStockByItemId(request.getItemId());
        if (currentStock == null) {
            currentStock = 0;
        }

        if (currentStock < request.getQty()) {
            throw new IllegalArgumentException(
                    String.format("Insufficient stock for item '%s'. Available: %d, Requested: %d",
                            item.getName(), currentStock, request.getQty())
            );
        }

        // 4. Create order
        Order order = new Order();
        order.setOrderNo(request.getOrderNo());
        order.setItemId(request.getItemId());
        order.setQty(request.getQty());
        order.setPrice(request.getPrice());
        Order saved = orderRepository.save(order);

        // 5. Create inventory withdrawal (auto deduct stock)
        Inventory withdrawal = new Inventory();
        withdrawal.setItemId(request.getItemId());
        withdrawal.setQty(request.getQty());
        withdrawal.setType("W"); // Withdrawal
        inventoryRepository.save(withdrawal);

        // 6. Get updated stock
        Integer updatedStock = itemRepository.getStockByItemId(request.getItemId());
        if (updatedStock == null) {
            updatedStock = 0;
        }

        return new OrderResponse(saved, item.getName(), updatedStock);
    }

    @Transactional
    public OrderResponse updateOrder(String orderNo, OrderUpdateRequest request) {
        // 1. Get existing order
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("Order not found with order number: " + orderNo));

        // Store old values untuk inventory adjustment
        Long oldItemId = order.getItemId();
        Integer oldQty = order.getQty();

        // 2. Update itemId if provided
        if (request.getItemId() != null) {
            if (!itemRepository.existsById(request.getItemId())) {
                throw new RuntimeException("Item not found with id: " + request.getItemId());
            }
            order.setItemId(request.getItemId());
        }

        // 3. Update qty if provided
        if (request.getQty() != null) {
            order.setQty(request.getQty());
        }

        // 4. Check stock availability for new item/qty
        Integer currentStock = itemRepository.getStockByItemId(order.getItemId());
        if (currentStock == null) {
            currentStock = 0;
        }

        // If item changed, need to check new item stock
        // If qty changed, need to calculate difference
        if (!oldItemId.equals(order.getItemId())) {
            // Item changed: check if new item has enough stock
            if (currentStock < order.getQty()) {
                String itemName = itemRepository.findById(order.getItemId())
                        .map(Item::getName)
                        .orElse("Unknown");
                throw new IllegalArgumentException(
                        String.format("Insufficient stock for item '%s'. Available: %d, Requested: %d",
                                itemName, currentStock, order.getQty())
                );
            }

            // Revert old withdrawal (add back old item stock)
            Inventory revertOldWithdrawal = new Inventory();
            revertOldWithdrawal.setItemId(oldItemId);
            revertOldWithdrawal.setQty(oldQty);
            revertOldWithdrawal.setType("T"); // Top Up to revert
            inventoryRepository.save(revertOldWithdrawal);

            // Create new withdrawal for new item
            Inventory newWithdrawal = new Inventory();
            newWithdrawal.setItemId(order.getItemId());
            newWithdrawal.setQty(order.getQty());
            newWithdrawal.setType("W"); // Withdrawal
            inventoryRepository.save(newWithdrawal);

        } else if (!oldQty.equals(order.getQty())) {
            // Same item, qty changed
            int qtyDifference = order.getQty() - oldQty;

            if (qtyDifference > 0) {
                // Qty increased: need more stock
                if (currentStock < qtyDifference) {
                    String itemName = itemRepository.findById(order.getItemId())
                            .map(Item::getName)
                            .orElse("Unknown");
                    throw new IllegalArgumentException(
                            String.format("Insufficient stock for item '%s'. Available: %d, Requested additional: %d",
                                    itemName, currentStock, qtyDifference)
                    );
                }

                // Additional withdrawal
                Inventory additionalWithdrawal = new Inventory();
                additionalWithdrawal.setItemId(order.getItemId());
                additionalWithdrawal.setQty(qtyDifference);
                additionalWithdrawal.setType("W"); // Withdrawal
                inventoryRepository.save(additionalWithdrawal);

            } else if (qtyDifference < 0) {
                // Qty decreased: return stock
                Inventory returnStock = new Inventory();
                returnStock.setItemId(order.getItemId());
                returnStock.setQty(Math.abs(qtyDifference));
                returnStock.setType("T"); // Top Up (return)
                inventoryRepository.save(returnStock);
            }
        }

        // 5. Update price if provided
        if (request.getPrice() != null) {
            order.setPrice(request.getPrice());
        }

        // 6. Save updated order
        Order updated = orderRepository.save(order);

        // 7. Get updated info
        String itemName = itemRepository.findById(updated.getItemId())
                .map(Item::getName)
                .orElse(null);

        Integer updatedStock = itemRepository.getStockByItemId(updated.getItemId());
        if (updatedStock == null) {
            updatedStock = 0;
        }

        return new OrderResponse(updated, itemName, updatedStock);
    }

    @Transactional
    public void deleteOrder(String orderNo) {
        // 1. Get order first
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("Order not found with order number: " + orderNo));

        // 2. Revert inventory withdrawal (return stock)
        Inventory returnStock = new Inventory();
        returnStock.setItemId(order.getItemId());
        returnStock.setQty(order.getQty());
        returnStock.setType("T");
        inventoryRepository.save(returnStock);

        // 3. Delete order
        orderRepository.deleteById(orderNo);
    }
}