package com.example.catalog.supplier;

public record SupplierResponse(long id, String name, String contactEmail) {

    static SupplierResponse from(Supplier supplier) {
        return new SupplierResponse(supplier.getId(), supplier.getName(), supplier.getContactEmail());
    }
}
