package com.gov.queue.common.enums;

import lombok.Getter;

@Getter
public enum DeviceTypeEnum {
    TICKET_MACHINE(1, "取号机"),
    EVALUATOR(2, "评价器"),
    LED_SCREEN(3, "LED显示屏"),
    VOICE_BROADCAST(4, "语音播报"),
    CALL_PAD(5, "叫号器");

    private final Integer code;
    private final String desc;

    DeviceTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
