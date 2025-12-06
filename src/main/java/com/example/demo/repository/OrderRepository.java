package com.example.demo.repository;

import com.example.demo.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

    Page<Order> findAll(Pageable pageable);

    Optional<Order> findByOrderNo(String orderNo);

    Page<Order> findByItemId(Long itemId, Pageable pageable);

    boolean existsByOrderNo(String orderNo);
}