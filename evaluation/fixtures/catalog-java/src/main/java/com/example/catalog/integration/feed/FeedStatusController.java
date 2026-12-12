package com.example.catalog.integration.feed;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FeedStatusController {

    private final FeedStats feedStats;

    public FeedStatusController(FeedStats feedStats) {
        this.feedStats = feedStats;
    }

    @GetMapping("/integration/feed/status")
    public FeedStatusResponse status() {
        return feedStats.snapshot();
    }
}
