package com.gov.queue.common.enums;

import lombok.Getter;

@Getter
public enum TicketStatusEnum {
    WAITING(10, "等候中"),
    CALLING(20, "叫号中"),
    PROCESSING(30, "办理中"),
    COMPLETED(40, "已完成"),
    PASSED(50, "过号"),
    CANCELLED(60, "已取消"),
    TRANSFERRED(70, "已转窗");

    private final Integer code;
    private final String desc;

    TicketStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TicketStatusEnum of(Integer code) {
        for (TicketStatusEnum e : values()) {
            if (e.code.equals(code)) return e;
        }
        return null;
    }
}
