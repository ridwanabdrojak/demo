package com.example.demo.repository;

import com.example.demo.entity.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Page<Inventory> findAll(Pageable pageable);

    List<Inventory> findByItemId(Long itemId);

    Page<Inventory> findByType(String type, Pageable pageable);

    Page<Inventory> findByItemId(Long itemId, Pageable pageable);
}