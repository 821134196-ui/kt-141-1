package com.gov.queue.statistics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.queue.common.enums.TicketSourceEnum;
import com.gov.queue.common.enums.TicketStatusEnum;
import com.gov.queue.domain.hall.entity.BusinessType;
import com.gov.queue.domain.hall.entity.ServiceHall;
import com.gov.queue.domain.hall.entity.ServiceWindow;
import com.gov.queue.domain.hall.mapper.ServiceHallMapper;
import com.gov.queue.domain.queue.entity.Ticket;
import com.gov.queue.domain.queue.mapper.TicketMapper;
import com.gov.queue.domain.statistics.dto.HallDailyReportVO;
import com.gov.queue.domain.statistics.entity.DailyStatistics;
import com.gov.queue.domain.statistics.mapper.DailyStatisticsMapper;
import com.gov.queue.hall.service.BusinessTypeService;
import com.gov.queue.hall.service.WindowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final TicketMapper ticketMapper;
    private final DailyStatisticsMapper dailyStatisticsMapper;
    private final ServiceHallMapper hallMapper;
    private final BusinessTypeService businessTypeService;
    private final WindowService windowService;

    public HallDailyReportVO generateHallDailyReport(Long hallId, LocalDate date) {
        ServiceHall hall = hallMapper.selectById(hallId);
        if (hall == null) return null;

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

        List<Ticket> tickets = ticketMapper.selectList(new LambdaQueryWrapper<Ticket>()
                .eq(Ticket::getHallId, hallId)
                .ge(Ticket::getCreatedAt, dayStart)
                .lt(Ticket::getCreatedAt, dayEnd));

        HallDailyReportVO vo = new HallDailyReportVO();
        vo.setHallId(hallId);
        vo.setHallName(hall.getHallName());
        vo.setStatDate(date);

        vo.setTotalIssued(tickets.size());
        vo.setOnsiteIssued((int) tickets.stream().filter(t -> TicketSourceEnum.ONSITE.getCode().equals(t.getSource())).count());
        vo.setAppointmentIssued((int) tickets.stream().filter(t -> TicketSourceEnum.APPOINTMENT.getCode().equals(t.getSource())).count());
        vo.setVipIssued((int) tickets.stream().filter(t -> t.getSource() != null && t.getSource() >= 3).count());

        List<Ticket> completed = tickets.stream()
                .filter(t -> TicketStatusEnum.COMPLETED.getCode().equals(t.getStatus()))
                .toList();
        vo.setCompletedCount(completed.size());
        vo.setPassedCount((int) tickets.stream().filter(t -> TicketStatusEnum.PASSED.getCode().equals(t.getStatus())).count());
        vo.setCancelledCount((int) tickets.stream().filter(t -> TicketStatusEnum.CANCELLED.getCode().equals(t.getStatus())).count());

        List<Integer> waitMinutes = new ArrayList<>();
        List<Integer> handleMinutes = new ArrayList<>();
        for (Ticket t : completed) {
            if (t.getFetchTime() != null && t.getStartProcessTime() != null) {
                waitMinutes.add((int) Duration.between(t.getFetchTime(), t.getStartProcessTime()).toMinutes());
            }
            if (t.getStartProcessTime() != null && t.getCompleteTime() != null) {
                handleMinutes.add((int) Duration.between(t.getStartProcessTime(), t.getCompleteTime()).toMinutes());
            }
        }
        vo.setAvgWaitMinutes(avg(waitMinutes));
        vo.setAvgHandleMinutes(avg(handleMinutes));
        vo.setMaxWaitMinutes(waitMinutes.stream().max(Integer::compareTo).orElse(0));

        Map<Integer, Long> hourCount = tickets.stream()
                .filter(t -> t.getFetchTime() != null)
                .collect(Collectors.groupingBy(t -> t.getFetchTime().getHour(), Collectors.counting()));
        vo.setPeakHour(hourCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(-1));

        List<HallDailyReportVO.BizStatItem> bizStats = new ArrayList<>();
        Map<Long, List<Ticket>> bizGroup = tickets.stream()
                .filter(t -> t.getBizId() != null)
                .collect(Collectors.groupingBy(Ticket::getBizId));
        for (Map.Entry<Long, List<Ticket>> e : bizGroup.entrySet()) {
            BusinessType biz = businessTypeService.getById(e.getKey());
            HallDailyReportVO.BizStatItem item = new HallDailyReportVO.BizStatItem();
            item.setBizId(e.getKey());
            item.setBizName(biz != null ? biz.getBizName() : "未知");
            item.setIssuedCount(e.getValue().size());
            List<Ticket> bizCompleted = e.getValue().stream()
                    .filter(t -> TicketStatusEnum.COMPLETED.getCode().equals(t.getStatus()))
                    .toList();
            item.setCompletedCount(bizCompleted.size());
            List<Integer> bWait = new ArrayList<>();
            List<Integer> bHandle = new ArrayList<>();
            for (Ticket t : bizCompleted) {
                if (t.getFetchTime() != null && t.getStartProcessTime() != null) {
                    bWait.add((int) Duration.between(t.getFetchTime(), t.getStartProcessTime()).toMinutes());
                }
                if (t.getStartProcessTime() != null && t.getCompleteTime() != null) {
                    bHandle.add((int) Duration.between(t.getStartProcessTime(), t.getCompleteTime()).toMinutes());
                }
            }
            item.setAvgWaitMinutes(avg(bWait));
            item.setAvgHandleMinutes(avg(bHandle));
            bizStats.add(item);
        }
        bizStats.sort(Comparator.comparing(HallDailyReportVO.BizStatItem::getIssuedCount).reversed());
        vo.setBizStats(bizStats);

        List<HallDailyReportVO.WindowEfficiencyItem> effList = new ArrayList<>();
        List<ServiceWindow> windows = windowService.listByHall(hallId, null, null);
        Map<Long, List<Ticket>> winGroup = completed.stream()
                .filter(t -> t.getWindowId() != null)
                .collect(Collectors.groupingBy(Ticket::getWindowId));
        for (ServiceWindow w : windows) {
            List<Ticket> wTickets = winGroup.getOrDefault(w.getId(), List.of());
            HallDailyReportVO.WindowEfficiencyItem item = new HallDailyReportVO.WindowEfficiencyItem();
            item.setWindowId(w.getId());
            item.setWindowNo(w.getWindowNo());
            item.setStaffName(w.getStaffName());
            item.setHandledCount(wTickets.size());
            List<Integer> wh = new ArrayList<>();
            for (Ticket t : wTickets) {
                if (t.getStartProcessTime() != null && t.getCompleteTime() != null) {
                    wh.add((int) Duration.between(t.getStartProcessTime(), t.getCompleteTime()).toMinutes());
                }
            }
            item.setAvgHandleMinutes(avg(wh));
            item.setSatisfactionScore(0);
            effList.add(item);
        }
        effList.sort(Comparator.comparing(HallDailyReportVO.WindowEfficiencyItem::getHandledCount).reversed());
        vo.setWindowEfficiencies(effList);

        List<HallDailyReportVO.HourDistributionItem> dist = new ArrayList<>();
        for (int h = 8; h <= 18; h++) {
            HallDailyReportVO.HourDistributionItem item = new HallDailyReportVO.HourDistributionItem();
            item.setHour(h);
            item.setIssuedCount(hourCount.getOrDefault(h, 0L).intValue());
            dist.add(item);
        }
        vo.setHourDistribution(dist);

        return vo;
    }

    public void persistDailyStatistics(Long hallId, LocalDate date) {
        HallDailyReportVO report = generateHallDailyReport(hallId, date);
        if (report == null) return;

        for (HallDailyReportVO.BizStatItem biz : report.getBizStats()) {
            DailyStatistics stat = new DailyStatistics();
            stat.setHallId(hallId);
            stat.setBizId(biz.getBizId());
            stat.setStatDate(date);
            stat.setTotalIssued(biz.getIssuedCount());
            stat.setCompletedCount(biz.getCompletedCount());
            stat.setAvgWaitMinutes(biz.getAvgWaitMinutes());
            stat.setAvgHandleMinutes(biz.getAvgHandleMinutes());
            dailyStatisticsMapper.insert(stat);
        }
        log.info("大厅日报统计已持久化: hallId={}, date={}", hallId, date);
    }

    private int avg(List<Integer> values) {
        if (values == null || values.isEmpty()) return 0;
        return (int) Math.round(values.stream().mapToInt(Integer::intValue).average().orElse(0));
    }
}
