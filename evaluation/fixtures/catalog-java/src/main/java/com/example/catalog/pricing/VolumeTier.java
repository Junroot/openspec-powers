package com.example.catalog.pricing;

public enum VolumeTier {
    NONE(1, 0),
    BULK(10, 5),
    WHOLESALE(100, 10);

    private final int minQuantity;
    private final int discountPercent;

    VolumeTier(int minQuantity, int discountPercent) {
        this.minQuantity = minQuantity;
        this.discountPercent = discountPercent;
    }

    public int discountPercent() {
        return discountPercent;
    }

    public static VolumeTier forQuantity(int quantity) {
        VolumeTier result = NONE;
        for (VolumeTier tier : values()) {
            if (quantity >= tier.minQuantity) {
                result = tier;
            }
        }
        return result;
    }
}
