package com.gov.queue.common.enums;

import lombok.Getter;

@Getter
public enum PassedHandleTypeEnum {
    POSTPONE(1, "顺延至队尾"),
    REINSERT(2, "重新插入当前位置后3位"),
    REFETCH(3, "重新取号");

    private final Integer code;
    private final String desc;

    PassedHandleTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
