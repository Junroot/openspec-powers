package com.example.catalog.shipping

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/shipping/notices")
class ShippingNoticeController(private val noticeService: ShippingNoticeService) {

    @PostMapping
    fun register(@RequestBody request: ShippingNoticeRequest): ShippingNoticeResponse =
        noticeService.register(request)

    @GetMapping("/{orderId}")
    fun get(@PathVariable orderId: Long): ShippingNoticeResponse = noticeService.getByOrder(orderId)
}
