package com.example.catalog.inventory;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockLevelRepository extends JpaRepository<StockLevel, Long> {

    List<StockLevel> findByItemId(Long itemId);

    List<StockLevel> findByWarehouseId(Long warehouseId);

    Optional<StockLevel> findByWarehouseIdAndItemId(Long warehouseId, Long itemId);
}
