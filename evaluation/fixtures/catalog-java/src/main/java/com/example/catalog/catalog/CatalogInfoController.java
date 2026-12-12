package com.example.catalog.catalog;

import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogInfoController {

    private final MessageSource messages;

    public CatalogInfoController(MessageSource messages) {
        this.messages = messages;
    }

    @GetMapping("/catalog")
    public Map<String, String> info() {
        return Map.of("title", messages.getMessage("catalog.title", null, Locale.getDefault()));
    }
}
