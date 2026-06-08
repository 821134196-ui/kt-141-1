package com.gov.queue.queue.engine;

import com.gov.queue.common.enums.PassedHandleTypeEnum;
import com.gov.queue.common.enums.TicketStatusEnum;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.queue.entity.Ticket;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PassedTicketReScheduler {

    private final InMemoryWaitingQueue waitingQueue;

    public Ticket reschedule(Ticket passedTicket, PassedHandleTypeEnum handleType) {
        passedTicket.setPassedCount(passedTicket.getPassedCount() == null ? 1 : passedTicket.getPassedCount() + 1);

        switch (handleType) {
            case POSTPONE -> postponeToTail(passedTicket);
            case REINSERT -> reinsertAfterCurrent(passedTicket);
            case REFETCH -> refetchNewTicket(passedTicket);
            default -> throw new BizException("不支持的过号处理方式");
        }

        passedTicket.setStatus(TicketStatusEnum.WAITING.getCode());
        passedTicket.setUpdatedAt(LocalDateTime.now());
        log.info("过号重排完成: ticketId={}, handleType={}, passedCount={}",
                passedTicket.getId(), handleType.getDesc(), passedTicket.getPassedCount());
        return passedTicket;
    }

    private void postponeToTail(Ticket ticket) {
        List<Ticket> waitingList = waitingQueue.getWaitingList(ticket.getBizId());
        if (!waitingList.isEmpty()) {
            int maxSeq = waitingList.stream()
                    .mapToInt(t -> t.getSequence() != null ? t.getSequence() : 0)
                    .max()
                    .orElse(ticket.getSequence());
            ticket.setSequence(maxSeq + 1);
        }
        ticket.setPriority(Math.max(0, ticket.getPriority() - 10));
        log.info("过号顺延至队尾: ticketId={}, newSeq={}, priorityDeducted=10",
                ticket.getId(), ticket.getSequence());
    }

    private void reinsertAfterCurrent(Ticket ticket) {
        int offset = 3;
        if (ticket.getPassedCount() > 1) {
            offset = 3 + ticket.getPassedCount() * 2;
        }
        ticket.setPriority(Math.max(0, ticket.getPriority() - 5));
        log.info("过号重新插入: ticketId={}, offset={}, priorityDeducted=5",
                ticket.getId(), offset);
    }

    private void refetchNewTicket(Ticket ticket) {
        ticket.setPriority(Math.max(0, ticket.getPriority() - 20));
        log.info("过号重新取号: ticketId={}, priorityDeducted=20", ticket.getId());
    }
}
