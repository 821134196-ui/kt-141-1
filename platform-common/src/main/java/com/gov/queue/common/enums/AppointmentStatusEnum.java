package com.gov.queue.common.enums;

import lombok.Getter;

@Getter
public enum AppointmentStatusEnum {
    PENDING(10, "待核销"),
    CHECKED_IN(20, "已核销取号"),
    NO_SHOW(30, "爽约"),
    CANCELLED(40, "已取消"),
    EXPIRED(50, "已过期");

    private final Integer code;
    private final String desc;

    AppointmentStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
