package com.gov.queue.push.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.queue.common.enums.TicketStatusEnum;
import com.gov.queue.common.enums.WindowStatusEnum;
import com.gov.queue.domain.call.entity.CallRecord;
import com.gov.queue.domain.call.mapper.CallRecordMapper;
import com.gov.queue.domain.hall.entity.BusinessType;
import com.gov.queue.domain.hall.entity.ServiceHall;
import com.gov.queue.domain.hall.entity.ServiceWindow;
import com.gov.queue.domain.hall.mapper.ServiceHallMapper;
import com.gov.queue.domain.push.dto.BigScreenDataDTO;
import com.gov.queue.domain.queue.entity.Ticket;
import com.gov.queue.domain.queue.mapper.TicketMapper;
import com.gov.queue.hall.service.BusinessTypeService;
import com.gov.queue.hall.service.WindowService;
import com.gov.queue.queue.engine.InMemoryWaitingQueue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BigScreenDataService {

    private final ServiceHallMapper hallMapper;
    private final TicketMapper ticketMapper;
    private final CallRecordMapper callRecordMapper;
    private final WindowService windowService;
    private final BusinessTypeService businessTypeService;
    private final InMemoryWaitingQueue waitingQueue;

    public BigScreenDataDTO getBigScreenData(Long hallId) {
        ServiceHall hall = hallMapper.selectById(hallId);
        if (hall == null) return null;

        BigScreenDataDTO dto = new BigScreenDataDTO();
        dto.setHallId(hallId);
        dto.setHallName(hall.getHallName());
        dto.setTimestamp(LocalDateTime.now());

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<Ticket> ticketWrapper = new LambdaQueryWrapper<Ticket>()
                .eq(Ticket::getHallId, hallId)
                .ge(Ticket::getCreatedAt, todayStart);

        Long totalIssued = ticketMapper.selectCount(ticketWrapper);
        dto.setTodayTotalIssued(totalIssued != null ? totalIssued.intValue() : 0);

        Long completed = ticketMapper.selectCount(ticketWrapper.clone()
                .eq(Ticket::getStatus, TicketStatusEnum.COMPLETED.getCode()));
        dto.setTodayCompleted(completed != null ? completed.intValue() : 0);

        Long waiting = ticketMapper.selectCount(ticketWrapper.clone()
                .eq(Ticket::getStatus, TicketStatusEnum.WAITING.getCode()));
        dto.setCurrentWaiting(waiting != null ? waiting.intValue() : 0);

        Long processing = ticketMapper.selectCount(ticketWrapper.clone()
                .eq(Ticket::getStatus, TicketStatusEnum.PROCESSING.getCode()));
        dto.setCurrentProcessing(processing != null ? processing.intValue() : 0);

        dto.setLatestCalls(buildLatestCalls(hallId));
        dto.setBizQueueOverview(buildBizQueueOverview(hallId));
        dto.setWindowStatusList(buildWindowStatus(hallId));

        return dto;
    }

    private List<BigScreenDataDTO.ScreenCallItem> buildLatestCalls(Long hallId) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        List<CallRecord> records = callRecordMapper.selectList(
                new LambdaQueryWrapper<CallRecord>()
                        .eq(CallRecord::getHallId, hallId)
                        .ge(CallRecord::getCallTime, todayStart)
                        .orderByDesc(CallRecord::getCallTime)
                        .last("LIMIT 5"));

        List<BigScreenDataDTO.ScreenCallItem> items = new ArrayList<>();
        for (CallRecord r : records) {
            BigScreenDataDTO.ScreenCallItem item = new BigScreenDataDTO.ScreenCallItem();
            item.setDisplayNo(r.getDisplayNo());
            item.setWindowNo(r.getWindowNo());
            item.setCallTime(r.getCallTime());
            Ticket t = ticketMapper.selectById(r.getTicketId());
            if (t != null) {
                item.setBizName(t.getBizName());
                item.setVoiceText(generateVoiceText(t.getDisplayNo(), t.getBizName(), r.getWindowNo()));
            }
            items.add(item);
        }
        return items;
    }

    private String generateVoiceText(String displayNo, String bizName, String windowNo) {
        return String.format("请%s号顾客，到%s号窗口办理%s业务", displayNo, windowNo, bizName);
    }

    private List<BigScreenDataDTO.ScreenBizQueueItem> buildBizQueueOverview(Long hallId) {
        List<BusinessType> bizList = businessTypeService.listByHall(hallId, 1);
        List<BigScreenDataDTO.ScreenBizQueueItem> items = new ArrayList<>();
        for (BusinessType biz : bizList) {
            BigScreenDataDTO.ScreenBizQueueItem item = new BigScreenDataDTO.ScreenBizQueueItem();
            item.setBizId(biz.getId());
            item.setBizName(biz.getBizName());
            int waitingCount = waitingQueue.getWaitingCount(biz.getId());
            item.setWaitingCount(waitingCount);
            int avgHandle = biz.getAvgHandleMinutes() != null ? biz.getAvgHandleMinutes() : 10;
            item.setEstimatedWaitMinutes(waitingCount * avgHandle);
            items.add(item);
        }
        return items;
    }

    private List<BigScreenDataDTO.ScreenWindowStatus> buildWindowStatus(Long hallId) {
        List<ServiceWindow> windows = windowService.listByHall(hallId, null, null);
        List<BigScreenDataDTO.ScreenWindowStatus> items = new ArrayList<>();
        for (ServiceWindow w : windows) {
            BigScreenDataDTO.ScreenWindowStatus s = new BigScreenDataDTO.ScreenWindowStatus();
            s.setWindowId(w.getId());
            s.setWindowNo(w.getWindowNo());
            s.setWindowName(w.getWindowName());
            s.setStaffName(w.getStaffName());
            s.setStatus(w.getStatus());
            Ticket processing = waitingQueue.getProcessing(w.getId());
            if (processing != null) {
                s.setCurrentDisplayNo(processing.getDisplayNo());
            }
            items.add(s);
        }
        return items;
    }
}
