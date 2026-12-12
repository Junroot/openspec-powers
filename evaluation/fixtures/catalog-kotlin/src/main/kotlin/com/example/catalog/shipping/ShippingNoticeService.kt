package com.example.catalog.shipping

import com.example.catalog.common.web.NotFoundException
import java.time.Instant
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ShippingNoticeService(
    private val noticeRepository: ShippingNoticeRepository,
    private val windowCalculator: DeliveryWindowCalculator,
) {

    @Transactional
    fun register(request: ShippingNoticeRequest): ShippingNoticeResponse {
        val notice = noticeRepository.save(
            ShippingNotice(request.orderId, request.carrier, Instant.now(), request.customerZone),
        )
        return toResponse(notice)
    }

    @Transactional(readOnly = true)
    fun getByOrder(orderId: Long): ShippingNoticeResponse {
        val notice = noticeRepository.findByOrderId(orderId)
            ?: throw NotFoundException("Shipping notice for order", orderId)
        return toResponse(notice)
    }

    private fun toResponse(notice: ShippingNotice) =
        ShippingNoticeResponse.from(notice, windowCalculator.windowFor(notice))
}
