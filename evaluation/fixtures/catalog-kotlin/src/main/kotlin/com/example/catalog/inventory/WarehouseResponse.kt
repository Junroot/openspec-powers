package com.example.catalog.inventory

data class WarehouseResponse(val id: Long, val code: String, val name: String, val city: String) {
    companion object {
        fun from(warehouse: Warehouse) =
            WarehouseResponse(warehouse.id!!, warehouse.code, warehouse.name, warehouse.city)
    }
}
