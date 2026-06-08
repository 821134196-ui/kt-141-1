package com.gov.queue.common.enums;

import lombok.Getter;

@Getter
public enum PriorityLevelEnum {
    NORMAL(0, "普通"),
    APPOINTMENT(10, "预约"),
    VETERAN(20, "军人优先"),
    ELDERLY(30, "老年人"),
    DISABLED(40, "残疾人"),
    VIP(50, "VIP客户");

    private final Integer level;
    private final String desc;

    PriorityLevelEnum(Integer level, String desc) {
        this.level = level;
        this.desc = desc;
    }

    public static PriorityLevelEnum of(Integer level) {
        for (PriorityLevelEnum e : values()) {
            if (e.level.equals(level)) return e;
        }
        return NORMAL;
    }
}
