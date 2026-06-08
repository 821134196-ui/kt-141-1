package com.gov.queue.call.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.queue.call.dto.CallTicketRequest;
import com.gov.queue.call.dto.HandlePassedRequest;
import com.gov.queue.call.dto.TransferWindowRequest;
import com.gov.queue.common.enums.PassedHandleTypeEnum;
import com.gov.queue.common.enums.TicketStatusEnum;
import com.gov.queue.common.enums.WindowStatusEnum;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.call.entity.CallRecord;
import com.gov.queue.domain.call.mapper.CallRecordMapper;
import com.gov.queue.domain.hall.entity.ServiceWindow;
import com.gov.queue.domain.queue.entity.Ticket;
import com.gov.queue.domain.queue.mapper.TicketMapper;
import com.gov.queue.hall.service.WindowService;
import com.gov.queue.queue.engine.InMemoryWaitingQueue;
import com.gov.queue.queue.engine.PassedTicketReScheduler;
import com.gov.queue.queue.engine.TicketFetchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CallFlowService {

    private final TicketMapper ticketMapper;
    private final CallRecordMapper callRecordMapper;
    private final WindowService windowService;
    private final InMemoryWaitingQueue waitingQueue;
    private final PassedTicketReScheduler passedTicketReScheduler;
    private final TicketFetchService ticketFetchService;

    @Transactional(rollbackFor = Exception.class)
    public Ticket callNext(CallTicketRequest request) {
        ServiceWindow window = windowService.getById(request.getWindowId());
        if (window == null) {
            throw new BizException("窗口不存在");
        }
        if (!WindowStatusEnum.OPEN.getCode().equals(window.getStatus())) {
            throw new BizException("窗口未开放，无法叫号");
        }

        Ticket ticket;
        if (request.getCallType() != null && request.getCallType() == 2 && request.getTicketId() != null) {
            ticket = ticketFetchService.getTicket(request.getTicketId());
            if (!TicketStatusEnum.WAITING.getCode().equals(ticket.getStatus())) {
                throw new BizException("该票号不在等候状态");
            }
            waitingQueue.removeTicket(ticket.getBizId(), ticket.getId());
        } else {
            List<Long> bizIds = windowService.listBizIdsByWindow(request.getWindowId());
            if (bizIds.isEmpty() && window.getBindBizId() != null) {
                bizIds = List.of(window.getBindBizId());
            }
            ticket = pollNextTicketFromBizList(bizIds);
            if (ticket == null) {
                throw new BizException("当前没有等候中的票号");
            }
        }

        ticket.setWindowId(window.getId());
        ticket.setWindowNo(window.getWindowNo());
        ticket.setStatus(TicketStatusEnum.CALLING.getCode());
        if (ticket.getFirstCallTime() == null) {
            ticket.setFirstCallTime(LocalDateTime.now());
        }
        ticket.setLastCallTime(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);

        saveCallRecord(ticket, window, request);

        log.info("叫号成功: ticketId={}, displayNo={}, windowId={}, windowNo={}",
                ticket.getId(), ticket.getDisplayNo(), window.getId(), window.getWindowNo());

        return ticket;
    }

    private Ticket pollNextTicketFromBizList(List<Long> bizIds) {
        Ticket best = null;
        Long bestBizId = null;
        for (Long bizId : bizIds) {
            Ticket peek = waitingQueue.peekNext(bizId);
            if (peek != null) {
                if (best == null || compareTicketPriority(peek, best) > 0) {
                    best = peek;
                    bestBizId = bizId;
                }
            }
        }
        if (best != null && bestBizId != null) {
            waitingQueue.removeTicket(bestBizId, best.getId());
        }
        return best;
    }

    private int compareTicketPriority(Ticket a, Ticket b) {
        int pa = a.getPriority() != null ? a.getPriority() : 0;
        int pb = b.getPriority() != null ? b.getPriority() : 0;
        if (pa != pb) return pa - pb;
        int sa = a.getSequence() != null ? a.getSequence() : 0;
        int sb = b.getSequence() != null ? b.getSequence() : 0;
        return sb - sa;
    }

    private void saveCallRecord(Ticket ticket, ServiceWindow window, CallTicketRequest request) {
        CallRecord record = new CallRecord();
        record.setTicketId(ticket.getId());
        record.setTicketNo(ticket.getTicketNo());
        record.setDisplayNo(ticket.getDisplayNo());
        record.setHallId(ticket.getHallId());
        record.setWindowId(window.getId());
        record.setWindowNo(window.getWindowNo());
        record.setStaffId(request.getStaffId() != null ? request.getStaffId() : window.getStaffId());
        record.setStaffName(window.getStaffName());
        record.setCallType(request.getCallType() != null ? request.getCallType() : 1);
        Long callCount = callRecordMapper.selectCount(new LambdaQueryWrapper<CallRecord>()
                .eq(CallRecord::getTicketId, ticket.getId()));
        record.setCallCount(callCount != null ? callCount.intValue() + 1 : 1);
        record.setCallTime(LocalDateTime.now());
        callRecordMapper.insert(record);
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket startProcessing(Long ticketId, Long windowId) {
        Ticket ticket = ticketFetchService.getTicket(ticketId);
        ticket.setStatus(TicketStatusEnum.PROCESSING.getCode());
        ticket.setStartProcessTime(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
        waitingQueue.setProcessing(windowId, ticket);
        log.info("开始办理: ticketId={}, displayNo={}, windowId={}", ticket.getId(), ticket.getDisplayNo(), windowId);
        return ticket;
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket completeProcessing(Long ticketId, Long windowId) {
        Ticket ticket = ticketFetchService.getTicket(ticketId);
        ticket.setStatus(TicketStatusEnum.COMPLETED.getCode());
        ticket.setCompleteTime(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
        waitingQueue.removeProcessing(windowId);
        log.info("办理完成: ticketId={}, displayNo={}", ticket.getId(), ticket.getDisplayNo());
        return ticket;
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket handlePassed(HandlePassedRequest request) {
        Ticket ticket = ticketFetchService.getTicket(request.getTicketId());
        if (!TicketStatusEnum.CALLING.getCode().equals(ticket.getStatus())) {
            throw new BizException("只有叫号中的票号才能处理过号");
        }

        ticket.setStatus(TicketStatusEnum.PASSED.getCode());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);

        PassedHandleTypeEnum handleType = PassedHandleTypeEnum.values()[request.getHandleType() - 1];
        Ticket rescheduled = passedTicketReScheduler.reschedule(ticket, handleType);

        ticketMapper.updateById(rescheduled);
        waitingQueue.updateTicketInQueue(rescheduled);

        log.info("过号处理: ticketId={}, handleType={}", ticket.getId(), handleType.getDesc());
        return rescheduled;
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket transferWindow(TransferWindowRequest request) {
        Ticket ticket = ticketFetchService.getTicket(request.getTicketId());
        ServiceWindow targetWindow = windowService.getById(request.getTargetWindowId());
        if (targetWindow == null) {
            throw new BizException("目标窗口不存在");
        }

        if (ticket.getWindowId() != null) {
            waitingQueue.removeProcessing(ticket.getWindowId());
        }

        ticket.setTransferFromWindowId(ticket.getWindowId());
        ticket.setWindowId(targetWindow.getId());
        ticket.setWindowNo(targetWindow.getWindowNo());
        ticket.setStatus(TicketStatusEnum.WAITING.getCode());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
        waitingQueue.addWaiting(ticket);

        log.info("窗口转移: ticketId={}, from={}, to={}", ticket.getId(),
                request.getFromWindowId(), request.getTargetWindowId());
        return ticket;
    }

    @Transactional(rollbackFor = Exception.class)
    public void pauseWindow(Long windowId, Long staffId) {
        windowService.changeStatus(windowId, WindowStatusEnum.PAUSED);
        Ticket processing = waitingQueue.removeProcessing(windowId);
        if (processing != null) {
            processing.setWindowId(null);
            processing.setStatus(TicketStatusEnum.WAITING.getCode());
            processing.setUpdatedAt(LocalDateTime.now());
            ticketMapper.updateById(processing);
            waitingQueue.addWaiting(processing);
            log.info("窗口暂停，办理中票号退回队列: ticketId={}", processing.getId());
        }
    }
}
