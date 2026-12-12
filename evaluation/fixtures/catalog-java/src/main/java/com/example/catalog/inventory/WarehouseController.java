package com.example.catalog.inventory;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WarehouseController {

    private final WarehouseRepository warehouseRepository;

    public WarehouseController(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    @GetMapping("/inventory/warehouses")
    public List<WarehouseResponse> list() {
        return warehouseRepository.findAll().stream().map(WarehouseResponse::from).toList();
    }
}
