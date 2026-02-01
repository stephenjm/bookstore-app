package com.springboot.starter.repository;

import com.springboot.starter.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByBookIsbn(String bookIsbn);
}
