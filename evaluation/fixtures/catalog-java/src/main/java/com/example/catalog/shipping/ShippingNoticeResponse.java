package com.example.catalog.shipping;

import com.example.catalog.common.time.DateTimeUtils;

public record ShippingNoticeResponse(long orderId, String carrier, String shippedAt, DeliveryWindow window) {

    static ShippingNoticeResponse from(ShippingNotice notice, DeliveryWindow window) {
        return new ShippingNoticeResponse(
                notice.getOrderId(),
                notice.getCarrier(),
                DateTimeUtils.formatForZone(notice.getShippedAt(), DateTimeUtils.zoneOrUtc(notice.getCustomerZone())),
                window);
    }
}
