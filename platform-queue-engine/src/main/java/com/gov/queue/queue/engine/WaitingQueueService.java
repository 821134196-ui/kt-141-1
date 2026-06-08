package com.gov.queue.queue.engine;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.queue.common.enums.TicketSourceEnum;
import com.gov.queue.common.enums.TicketStatusEnum;
import com.gov.queue.domain.hall.entity.BusinessType;
import com.gov.queue.domain.queue.dto.TicketVO;
import com.gov.queue.domain.queue.dto.WaitingQueueVO;
import com.gov.queue.domain.queue.entity.Ticket;
import com.gov.queue.domain.queue.mapper.TicketMapper;
import com.gov.queue.hall.service.BusinessTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WaitingQueueService {

    private final InMemoryWaitingQueue waitingQueue;
    private final TicketMapper ticketMapper;
    private final BusinessTypeService businessTypeService;

    public WaitingQueueVO getWaitingQueue(Long hallId, Long bizId) {
        BusinessType biz = businessTypeService.getById(bizId);
        String bizName = biz != null ? biz.getBizName() : "";
        Integer avgHandleMinutes = biz != null && biz.getAvgHandleMinutes() != null ? biz.getAvgHandleMinutes() : 10;

        WaitingQueueVO vo = new WaitingQueueVO();
        vo.setBizId(bizId);
        vo.setBizName(bizName);

        List<Ticket> waitingList = waitingQueue.getWaitingList(bizId);
        List<TicketVO> waitingVOList = new ArrayList<>();
        int aheadCount = 0;
        for (Ticket t : waitingList) {
            TicketVO tvo = convertToVO(t, aheadCount, avgHandleMinutes);
            waitingVOList.add(tvo);
            aheadCount++;
        }
        vo.setWaitingList(waitingVOList);
        vo.setWaitingCount(waitingList.size());

        List<Ticket> processingList = ticketMapper.selectList(new LambdaQueryWrapper<Ticket>()
                .eq(Ticket::getBizId, bizId)
                .eq(Ticket::getStatus, TicketStatusEnum.PROCESSING.getCode()));
        List<TicketVO> processingVOList = processingList.stream()
                .map(t -> convertToVO(t, 0, 0))
                .toList();
        vo.setProcessingList(processingVOList);
        vo.setProcessingCount(processingList.size());

        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        Long calledCount = ticketMapper.selectCount(new LambdaQueryWrapper<Ticket>()
                .eq(Ticket::getBizId, bizId)
                .ge(Ticket::getFirstCallTime, todayStart));
        vo.setCalledCount(calledCount != null ? calledCount.intValue() : 0);

        if (!waitingList.isEmpty()) {
            Ticket first = waitingList.get(0);
            if (first.getFetchTime() != null) {
                long waitedMinutes = Duration.between(first.getFetchTime(), LocalDateTime.now()).toMinutes();
                vo.setAvgWaitMinutes((int) Math.max(waitedMinutes, (long) avgHandleMinutes * Math.max(0, waitingList.size() - 1)));
            } else {
                vo.setAvgWaitMinutes(avgHandleMinutes * waitingList.size());
            }
        } else {
            vo.setAvgWaitMinutes(0);
        }

        return vo;
    }

    public TicketVO getTicketDetail(Long ticketId) {
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) return null;

        int aheadCount = 0;
        if (TicketStatusEnum.WAITING.getCode().equals(ticket.getStatus())) {
            List<Ticket> waitingList = waitingQueue.getWaitingList(ticket.getBizId());
            for (Ticket t : waitingList) {
                if (t.getId().equals(ticketId)) break;
                aheadCount++;
            }
        }

        BusinessType biz = businessTypeService.getById(ticket.getBizId());
        int avgHandle = biz != null && biz.getAvgHandleMinutes() != null ? biz.getAvgHandleMinutes() : 10;

        return convertToVO(ticket, aheadCount, avgHandle);
    }

    private TicketVO convertToVO(Ticket ticket, int aheadCount, int avgHandleMinutes) {
        TicketVO vo = new TicketVO();
        vo.setId(ticket.getId());
        vo.setTicketNo(ticket.getTicketNo());
        vo.setDisplayNo(ticket.getDisplayNo());
        vo.setHallId(ticket.getHallId());
        vo.setBizId(ticket.getBizId());
        vo.setBizCode(ticket.getBizCode());
        vo.setBizName(ticket.getBizName());
        vo.setWindowId(ticket.getWindowId());
        vo.setWindowNo(ticket.getWindowNo());
        vo.setSource(ticket.getSource());
        vo.setSourceDesc(ticket.getSource() != null ? TicketSourceEnum.values()[ticket.getSource() - 1].getDesc() : "");
        vo.setPriority(ticket.getPriority());
        vo.setStatus(ticket.getStatus());
        TicketStatusEnum statusEnum = ticket.getStatus() != null ? TicketStatusEnum.of(ticket.getStatus()) : null;
        vo.setStatusDesc(statusEnum != null ? statusEnum.getDesc() : "");
        vo.setSequence(ticket.getSequence());
        vo.setAheadCount(aheadCount);
        vo.setEstimatedWaitMinutes(aheadCount * avgHandleMinutes);
        vo.setCustomerName(ticket.getCustomerName());
        vo.setCustomerPhone(ticket.getCustomerPhone());
        vo.setFetchTime(ticket.getFetchTime());
        vo.setFirstCallTime(ticket.getFirstCallTime());
        return vo;
    }
}
