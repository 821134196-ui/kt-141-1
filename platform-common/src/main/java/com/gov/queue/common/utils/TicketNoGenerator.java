package com.gov.queue.common.utils;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TicketNoGenerator {

    public static String generate(String bizTypeCode, long sequence) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("%s%s%04d", bizTypeCode, date, sequence);
    }

    public static String generateDisplayNo(String bizTypeCode, long sequence) {
        return String.format("%s%03d", bizTypeCode, sequence % 1000);
    }
}
