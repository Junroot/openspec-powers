package com.example.catalog.bundle;

public record BundleRequest(long points, int quantity, int priority, String reference, String source) {
}
