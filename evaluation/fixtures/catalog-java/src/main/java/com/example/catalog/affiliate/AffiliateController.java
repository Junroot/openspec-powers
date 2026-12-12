package com.example.catalog.affiliate;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/affiliates")
public class AffiliateController {

    private final AffiliateService affiliateService;

    public AffiliateController(AffiliateService affiliateService) {
        this.affiliateService = affiliateService;
    }

    @GetMapping
    public List<AffiliateResponse> list() {
        return affiliateService.list();
    }

    @GetMapping("/{id}")
    public AffiliateResponse get(@PathVariable long id) {
        return affiliateService.get(id);
    }

    @PostMapping
    public AffiliateResponse create(@RequestBody AffiliateRequest request) {
        return affiliateService.create(request);
    }

    @GetMapping("/recent")
    public List<AffiliateResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return affiliateService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public AffiliateItemView item(@PathVariable long id) {
        return affiliateService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public AffiliatePriceView price(@PathVariable long id) {
        return affiliateService.priceView(id);
    }
}
