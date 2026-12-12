package com.example.catalog.admin;

import java.lang.management.ManagementFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminStatusController {

    private final String application;

    public AdminStatusController(@Value("${spring.application.name:catalog}") String application) {
        this.application = application;
    }

    @GetMapping("/admin/status")
    public StatusResponse status() {
        long uptimeMillis = ManagementFactory.getRuntimeMXBean().getUptime();
        return new StatusResponse(application, uptimeMillis / 1000);
    }
}
