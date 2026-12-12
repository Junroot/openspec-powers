package com.example.catalog.banner;

public record BannerRequest(long points, String label, boolean active, int attempts) {
}
