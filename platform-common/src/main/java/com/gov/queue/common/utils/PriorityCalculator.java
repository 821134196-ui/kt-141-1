package com.gov.queue.common.utils;

import com.gov.queue.common.enums.PriorityLevelEnum;
import com.gov.queue.common.enums.TicketSourceEnum;

public class PriorityCalculator {

    public static final int APPOINTMENT_BONUS = 5;
    public static final int VIP_BONUS = 50;
    public static final int GREEN_CHANNEL_BONUS = 40;

    public static int calculate(TicketSourceEnum source, PriorityLevelEnum level) {
        int priority = 0;
        if (source != null) {
            switch (source) {
                case VIP -> priority += VIP_BONUS;
                case GREEN_CHANNEL -> priority += GREEN_CHANNEL_BONUS;
                case APPOINTMENT -> priority += APPOINTMENT_BONUS;
                default -> priority += 0;
            }
        }
        if (level != null) {
            priority += level.getLevel();
        }
        return priority;
    }
}
