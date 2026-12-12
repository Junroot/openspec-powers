package com.example.catalog.legacy;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class LegacyReportDates {

    public String today() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd");
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date());
    }
}
