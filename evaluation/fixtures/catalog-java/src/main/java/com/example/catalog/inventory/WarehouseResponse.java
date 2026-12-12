package com.example.catalog.inventory;

public record WarehouseResponse(long id, String code, String name) {

    static WarehouseResponse from(Warehouse warehouse) {
        return new WarehouseResponse(warehouse.getId(), warehouse.getCode(), warehouse.getName());
    }
}
