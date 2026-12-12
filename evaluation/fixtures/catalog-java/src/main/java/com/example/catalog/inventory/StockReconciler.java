package com.example.catalog.inventory;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class StockReconciler {

    private static final Logger log = LoggerFactory.getLogger(StockReconciler.class);

    private final WarehouseRepository warehouseRepository;
    private final StockLevelRepository stockLevelRepository;

    public StockReconciler(WarehouseRepository warehouseRepository, StockLevelRepository stockLevelRepository) {
        this.warehouseRepository = warehouseRepository;
        this.stockLevelRepository = stockLevelRepository;
    }

    @Scheduled(cron = "0 30 2 * * *")
    @Transactional
    public void reconcile() {
        List<Warehouse> warehouses = warehouseRepository.findAll();
        for (Warehouse warehouse : warehouses) {
            for (StockLevel level : stockLevelRepository.findByWarehouseId(warehouse.getId())) {
                if (level.normalize()) {
                    stockLevelRepository.save(level);
                }
            }
        }
        log.info("Reconcilation finished for {} warehouses", warehouses.size());
    }
}
