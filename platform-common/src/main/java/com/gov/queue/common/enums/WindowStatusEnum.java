package com.gov.queue.common.enums;

import lombok.Getter;

@Getter
public enum WindowStatusEnum {
    OPEN(1, "开放"),
    PAUSED(2, "暂停"),
    CLOSED(0, "关闭");

    private final Integer code;
    private final String desc;

    WindowStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static WindowStatusEnum of(Integer code) {
        for (WindowStatusEnum e : values()) {
            if (e.code.equals(code)) return e;
        }
        return null;
    }
}
