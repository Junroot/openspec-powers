package com.example.catalog.membership;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MembershipJob {

    private static final Logger log = LoggerFactory.getLogger(MembershipJob.class);

    private final MembershipService membershipService;

    public MembershipJob(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @Scheduled(cron = "0 45 1 * * *")
    public void run() {
        int touched = membershipService.sweep();
        log.info("Membership sweep touched {} rows", touched);
    }
}
