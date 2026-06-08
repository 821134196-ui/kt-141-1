package com.gov.queue.call.controller;

import com.gov.queue.call.dto.CallTicketRequest;
import com.gov.queue.call.dto.HandlePassedRequest;
import com.gov.queue.call.dto.TransferWindowRequest;
import com.gov.queue.call.service.CallFlowService;
import com.gov.queue.common.result.Result;
import com.gov.queue.domain.queue.entity.Ticket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "叫号流转")
@RestController
@RequestMapping("/api/call")
@RequiredArgsConstructor
public class CallFlowController {

    private final CallFlowService callFlowService;

    @Operation(summary = "叫号（顺序/指定票号/重叫）")
    @PostMapping("/next")
    public Result<Ticket> callNext(@Valid @RequestBody CallTicketRequest request) {
        return Result.success(callFlowService.callNext(request));
    }

    @Operation(summary = "开始办理")
    @PostMapping("/start")
    public Result<Ticket> startProcessing(@RequestParam Long ticketId, @RequestParam Long windowId) {
        return Result.success(callFlowService.startProcessing(ticketId, windowId));
    }

    @Operation(summary = "完成办理")
    @PostMapping("/complete")
    public Result<Ticket> completeProcessing(@RequestParam Long ticketId, @RequestParam Long windowId) {
        return Result.success(callFlowService.completeProcessing(ticketId, windowId));
    }

    @Operation(summary = "过号处理（顺延/重插/重取）")
    @PostMapping("/passed")
    public Result<Ticket> handlePassed(@Valid @RequestBody HandlePassedRequest request) {
        return Result.success(callFlowService.handlePassed(request));
    }

    @Operation(summary = "转移窗口")
    @PostMapping("/transfer")
    public Result<Ticket> transferWindow(@Valid @RequestBody TransferWindowRequest request) {
        return Result.success(callFlowService.transferWindow(request));
    }

    @Operation(summary = "暂停窗口服务（退回办理中票号）")
    @PostMapping("/pause-window")
    public Result<Void> pauseWindow(@RequestParam Long windowId, @RequestParam(required = false) Long staffId) {
        callFlowService.pauseWindow(windowId, staffId);
        return Result.success();
    }
}
