package com.example.demo.repository;

import com.example.demo.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    Page<Item> findAll(Pageable pageable);

    @Query(value = """
        SELECT COALESCE(SUM(CASE 
            WHEN type = 'T' THEN qty 
            WHEN type = 'W' THEN -qty 
            ELSE 0 
        END), 0) as stock
        FROM inventory 
        WHERE item_id = :itemId
        """,
            nativeQuery = true)
    Integer getStockByItemId(@Param("itemId") Long itemId);

    @Query(value = """
        SELECT 
            item_id,
            COALESCE(SUM(CASE 
                WHEN type = 'T' THEN qty 
                WHEN type = 'W' THEN -qty 
                ELSE 0 
            END), 0) as stock
        FROM inventory 
        GROUP BY item_id
        """,
            nativeQuery = true)
    java.util.List<Map<String, Object>> getAllStocks();
}