package com.example.catalog.shipping;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/shipping/notices")
public class ShippingNoticeController {

    private final ShippingNoticeService noticeService;

    public ShippingNoticeController(ShippingNoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @PostMapping
    public ShippingNoticeResponse register(@RequestBody ShippingNoticeRequest request) {
        return noticeService.register(request);
    }

    @GetMapping("/{orderId}")
    public ShippingNoticeResponse get(@PathVariable long orderId) {
        return noticeService.getByOrder(orderId);
    }
}
