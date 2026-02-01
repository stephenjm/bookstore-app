package com.springboot.starter.repository;

import com.springboot.starter.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByBookIsbn(String bookIsbn);

    // Pessimistic locking: SELECT...FOR UPDATE
    // Locks the row exclusively until transaction ends
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.bookIsbn = :isbn")
    Optional<Inventory> findByBookIsbnForUpdate(String isbn);
}
