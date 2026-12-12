package com.example.catalog.admin;

import com.example.catalog.pricing.BulkRepricer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/pricing")
public class PricingAdminController {

    private final BulkRepricer bulkRepricer;

    public PricingAdminController(BulkRepricer bulkRepricer) {
        this.bulkRepricer = bulkRepricer;
    }

    @PostMapping("/markup")
    public MarkupResponse markup(@RequestParam int percent) {
        if (percent < 1 || percent > 50) {
            throw new IllegalArgumentException("Markup must be between 1 and 50 percent");
        }
        return new MarkupResponse(bulkRepricer.applyMarkup(percent));
    }
}
