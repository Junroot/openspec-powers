package com.example.catalog.reporting.legacy;

import com.example.catalog.order.Order;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

public class LegacyOrderReport {

    public String render(List<Order> orders) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd");
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        StringBuilder report = new StringBuilder();
        for (Order order : orders) {
            report.append(format.format(Date.from(order.getCreatedAt())))
                    .append(' ')
                    .append(order.getId())
                    .append(' ')
                    .append(order.getAmountWon())
                    .append('\n');
        }
        return report.toString();
    }
}
