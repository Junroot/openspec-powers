package com.example.catalog.returns;

public record ReturnRequestRequest(String channel, Long customerId, String reference) {
}
