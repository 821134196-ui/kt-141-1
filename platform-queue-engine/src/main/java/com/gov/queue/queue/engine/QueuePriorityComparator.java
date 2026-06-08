package com.gov.queue.queue.engine;

import com.gov.queue.common.enums.PriorityLevelEnum;
import com.gov.queue.common.enums.TicketSourceEnum;
import com.gov.queue.common.utils.PriorityCalculator;
import com.gov.queue.domain.queue.entity.Ticket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Slf4j
@Component
public class QueuePriorityComparator implements Comparator<Ticket> {

    @Override
    public int compare(Ticket t1, Ticket t2) {
        int p1 = t1.getPriority() != null ? t1.getPriority() : 0;
        int p2 = t2.getPriority() != null ? t2.getPriority() : 0;

        if (p1 != p2) {
            return p2 - p1;
        }

        int seq1 = t1.getSequence() != null ? t1.getSequence() : 0;
        int seq2 = t2.getSequence() != null ? t2.getSequence() : 0;
        return seq1 - seq2;
    }

    public static int calculatePriority(TicketSourceEnum source, PriorityLevelEnum level) {
        return PriorityCalculator.calculate(source, level);
    }
}
