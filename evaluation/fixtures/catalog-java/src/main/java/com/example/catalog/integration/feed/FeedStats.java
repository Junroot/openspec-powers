package com.example.catalog.integration.feed;

import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

@Component
public class FeedStats {

    private final AtomicLong applied = new AtomicLong();
    private final AtomicLong skipped = new AtomicLong();

    void recordApplied() {
        applied.incrementAndGet();
    }

    void recordSkipped() {
        skipped.incrementAndGet();
    }

    FeedStatusResponse snapshot() {
        return new FeedStatusResponse(applied.get(), skipped.get());
    }
}
