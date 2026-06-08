package com.gov.queue.queue.engine;

import com.gov.queue.common.enums.TicketStatusEnum;
import com.gov.queue.domain.queue.entity.Ticket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;

@Slf4j
@Component
public class InMemoryWaitingQueue {

    private final Map<Long, PriorityBlockingQueue<Ticket>> waitingQueueMap = new ConcurrentHashMap<>();
    private final Map<Long, Ticket> processingMap = new ConcurrentHashMap<>();

    private PriorityBlockingQueue<Ticket> getQueue(Long bizId) {
        return waitingQueueMap.computeIfAbsent(bizId, k ->
                new PriorityBlockingQueue<>(1000, new QueuePriorityComparator()));
    }

    public void addWaiting(Ticket ticket) {
        getQueue(ticket.getBizId()).offer(ticket);
        log.info("加入等候队列: bizId={}, ticketId={}, displayNo={}, priority={}, seq={}",
                ticket.getBizId(), ticket.getId(), ticket.getDisplayNo(),
                ticket.getPriority(), ticket.getSequence());
    }

    public Ticket pollNext(Long bizId) {
        Ticket ticket = getQueue(bizId).poll();
        if (ticket != null) {
            log.info("从等候队列取出下一位: bizId={}, ticketId={}, displayNo={}",
                    bizId, ticket.getId(), ticket.getDisplayNo());
        }
        return ticket;
    }

    public Ticket peekNext(Long bizId) {
        return getQueue(bizId).peek();
    }

    public List<Ticket> getWaitingList(Long bizId) {
        PriorityBlockingQueue<Ticket> queue = waitingQueueMap.get(bizId);
        if (queue == null) return new ArrayList<>();
        List<Ticket> list = new ArrayList<>(queue);
        list.sort(new QueuePriorityComparator());
        return list;
    }

    public int getWaitingCount(Long bizId) {
        PriorityBlockingQueue<Ticket> queue = waitingQueueMap.get(bizId);
        return queue == null ? 0 : queue.size();
    }

    public void removeTicket(Long bizId, Long ticketId) {
        PriorityBlockingQueue<Ticket> queue = waitingQueueMap.get(bizId);
        if (queue != null) {
            queue.removeIf(t -> ticketId.equals(t.getId()));
        }
    }

    public void setProcessing(Long windowId, Ticket ticket) {
        ticket.setStatus(TicketStatusEnum.PROCESSING.getCode());
        processingMap.put(windowId, ticket);
    }

    public Ticket getProcessing(Long windowId) {
        return processingMap.get(windowId);
    }

    public Ticket removeProcessing(Long windowId) {
        return processingMap.remove(windowId);
    }

    public void updateTicketInQueue(Ticket ticket) {
        removeTicket(ticket.getBizId(), ticket.getId());
        if (TicketStatusEnum.WAITING.getCode().equals(ticket.getStatus())) {
            addWaiting(ticket);
        }
    }
}
