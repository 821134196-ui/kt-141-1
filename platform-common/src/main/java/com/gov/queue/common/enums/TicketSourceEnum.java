package com.gov.queue.common.enums;

import lombok.Getter;

@Getter
public enum TicketSourceEnum {
    ONSITE(1, "现场取号"),
    APPOINTMENT(2, "预约取号"),
    VIP(3, "VIP绿色通道"),
    GREEN_CHANNEL(4, "绿色通道(老人/残疾人等)");

    private final Integer code;
    private final String desc;

    TicketSourceEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
