package com.gov.queue.queue.controller;

import com.gov.queue.common.result.Result;
import com.gov.queue.domain.queue.dto.FetchTicketRequest;
import com.gov.queue.domain.queue.dto.TicketVO;
import com.gov.queue.domain.queue.dto.WaitingQueueVO;
import com.gov.queue.domain.queue.entity.Ticket;
import com.gov.queue.queue.engine.TicketFetchService;
import com.gov.queue.queue.engine.WaitingQueueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "取号与等候队列")
@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
public class QueueController {

    private final TicketFetchService ticketFetchService;
    private final WaitingQueueService waitingQueueService;

    @Operation(summary = "取号（现场/预约/VIP/绿色通道）")
    @PostMapping("/fetch")
    public Result<Ticket> fetchTicket(@Valid @RequestBody FetchTicketRequest request) {
        return Result.success(ticketFetchService.fetchTicket(request));
    }

    @Operation(summary = "获取某业务的当前等候队列")
    @GetMapping("/waiting")
    public Result<WaitingQueueVO> getWaitingQueue(@RequestParam Long hallId,
                                                  @RequestParam Long bizId) {
        return Result.success(waitingQueueService.getWaitingQueue(hallId, bizId));
    }

    @Operation(summary = "查询票号详情（含前方等候人数与预计时长）")
    @GetMapping("/ticket/{ticketId}")
    public Result<TicketVO> getTicketDetail(@PathVariable Long ticketId) {
        return Result.success(waitingQueueService.getTicketDetail(ticketId));
    }
}
