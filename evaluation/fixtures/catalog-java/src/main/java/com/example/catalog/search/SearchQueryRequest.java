package com.example.catalog.search;

public record SearchQueryRequest(String note, String label, boolean active, Long itemId) {
}
