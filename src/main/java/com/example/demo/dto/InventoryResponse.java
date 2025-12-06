package com.example.demo.dto;

import com.example.demo.entity.Inventory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {
    private Long id;
    private Long itemId;
    private String itemName;
    private Integer qty;
    private String type;
    private String typeDescription; // "Top Up" or "Withdrawal"

    // Constructor dari Entity
    public InventoryResponse(Inventory inventory) {
        this.id = inventory.getId();
        this.itemId = inventory.getItemId();
        this.qty = inventory.getQty();
        this.type = inventory.getType();
        this.typeDescription = "T".equals(inventory.getType()) ? "Top Up" : "Withdrawal";
    }

    // Constructor dengan item name
    public InventoryResponse(Inventory inventory, String itemName) {
        this(inventory);
        this.itemName = itemName;
    }
}