package com.example.catalog.fraud.settings;

public record FraudCheckSettingRequest(String title, long points, String label, String region, String reason) {
}
