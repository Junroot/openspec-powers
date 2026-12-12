package com.example.catalog.customer;

public record CustomerResponse(long id, String name, String email, String zone) {

    static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail(), customer.getZone());
    }
}
