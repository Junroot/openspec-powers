package com.example.catalog.inventory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final StockLevelRepository stockLevelRepository;

    public StockService(StockLevelRepository stockLevelRepository) {
        this.stockLevelRepository = stockLevelRepository;
    }

    @Transactional(readOnly = true)
    public StockLevelResponse availability(long itemId) {
        int onHand = 0;
        int reserved = 0;
        for (StockLevel level : stockLevelRepository.findByItemId(itemId)) {
            onHand += level.getOnHand();
            reserved += level.getReserved();
        }
        return new StockLevelResponse(itemId, onHand, reserved, onHand - reserved);
    }

    @Transactional
    public StockLevelResponse adjust(StockAdjustRequest request) {
        StockLevel level = stockLevelRepository.findByWarehouseIdAndItemId(request.warehouseId(), request.itemId())
                .orElseGet(() -> new StockLevel(request.warehouseId(), request.itemId(), 0, 0));
        level.adjust(request.delta());
        stockLevelRepository.save(level);
        return availability(request.itemId());
    }
}
