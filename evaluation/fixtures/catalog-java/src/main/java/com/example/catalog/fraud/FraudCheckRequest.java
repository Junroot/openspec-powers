package com.example.catalog.fraud;

public record FraudCheckRequest(String channel, String region, String locale, String source) {
}
