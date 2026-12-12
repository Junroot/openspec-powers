package com.example.catalog.supplier

data class SupplierResponse(val id: Long, val name: String, val contactEmail: String) {
    companion object {
        fun from(supplier: Supplier) = SupplierResponse(supplier.id!!, supplier.name, supplier.contactEmail)
    }
}
