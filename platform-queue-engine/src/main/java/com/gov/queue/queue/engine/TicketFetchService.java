package com.gov.queue.queue.engine;

import com.gov.queue.common.enums.TicketSourceEnum;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.queue.dto.FetchTicketRequest;
import com.gov.queue.domain.queue.entity.Ticket;
import com.gov.queue.domain.queue.mapper.TicketMapper;
import com.gov.queue.common.utils.TicketNoGenerator;
import com.gov.queue.common.enums.TicketStatusEnum;
import com.gov.queue.common.enums.PriorityLevelEnum;
import com.gov.queue.domain.hall.entity.BusinessType;
import com.gov.queue.hall.service.BusinessTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketFetchService {

    private final TicketMapper ticketMapper;
    private final BusinessTypeService businessTypeService;
    private final InMemoryWaitingQueue waitingQueue;
    private final RedissonClient redissonClient;

    @Transactional(rollbackFor = Exception.class)
    public Ticket fetchTicket(FetchTicketRequest request) {
        BusinessType biz = businessTypeService.getById(request.getBizId());
        if (biz == null) {
            throw new BizException("业务类型不存在");
        }

        Long seq = generateSequence(request.getHallId(), request.getBizId(), request.getSource());
        int priority = QueuePriorityComparator.calculatePriority(
                TicketSourceEnum.values()[request.getSource() - 1],
                PriorityLevelEnum.of(request.getPriorityLevel())
        );

        Ticket ticket = new Ticket();
        ticket.setTicketNo(TicketNoGenerator.generate(biz.getBizCode(), seq));
        ticket.setDisplayNo(TicketNoGenerator.generateDisplayNo(biz.getBizCode(), seq));
        ticket.setHallId(request.getHallId());
        ticket.setBizId(request.getBizId());
        ticket.setBizCode(biz.getBizCode());
        ticket.setBizName(biz.getBizName());
        ticket.setSource(request.getSource());
        ticket.setPriority(priority);
        ticket.setPriorityLevel(request.getPriorityLevel());
        ticket.setStatus(TicketStatusEnum.WAITING.getCode());
        ticket.setSequence(seq.intValue());
        ticket.setCustomerName(request.getCustomerName());
        ticket.setCustomerPhone(request.getCustomerPhone());
        ticket.setCustomerIdCard(request.getCustomerIdCard());
        ticket.setAppointmentId(request.getAppointmentId());
        ticket.setPassedCount(0);
        ticket.setFetchTime(LocalDateTime.now());
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());

        ticketMapper.insert(ticket);
        waitingQueue.addWaiting(ticket);

        log.info("取号成功: ticketId={}, ticketNo={}, displayNo={}, source={}, priority={}, seq={}",
                ticket.getId(), ticket.getTicketNo(), ticket.getDisplayNo(),
                request.getSource(), priority, seq);

        return ticket;
    }

    private Long generateSequence(Long hallId, Long bizId, Integer source) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String sourcePrefix = switch (source) {
            case 2 -> "A";
            case 3, 4 -> "V";
            default -> "N";
        };
        String key = String.format("queue:seq:%s:%d:%d:%s", sourcePrefix, hallId, bizId, dateStr);
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        long seq = atomicLong.incrementAndGet();
        if (seq == 1) {
            atomicLong.expire(java.util.concurrent.TimeUnit.DAYS, 2);
        }
        return seq;
    }

    public Ticket getTicket(Long ticketId) {
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new BizException("票号不存在");
        }
        return ticket;
    }
}
