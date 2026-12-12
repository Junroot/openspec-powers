package com.example.catalog.search;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SearchQueryJob {

    private static final Logger log = LoggerFactory.getLogger(SearchQueryJob.class);

    private final SearchQueryService searchQueryService;

    public SearchQueryJob(SearchQueryService searchQueryService) {
        this.searchQueryService = searchQueryService;
    }

    @Scheduled(cron = "0 32 5 * * *")
    public void run() {
        int touched = searchQueryService.sweep();
        log.info("Search query sweep touched {} rows", touched);
    }
}
