package com.gov.queue.statistics.controller;

import com.gov.queue.common.result.Result;
import com.gov.queue.domain.statistics.dto.HallDailyReportVO;
import com.gov.queue.statistics.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "统计报表")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "获取大厅日报（含业务/窗口/时段维度）")
    @GetMapping("/hall/{hallId}/daily")
    public Result<HallDailyReportVO> getHallDailyReport(
            @PathVariable Long hallId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return Result.success(statisticsService.generateHallDailyReport(hallId, date));
    }
}
