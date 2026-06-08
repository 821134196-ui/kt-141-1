package com.gov.queue.appointment.controller;

import com.gov.queue.appointment.dto.CreateAppointmentRequest;
import com.gov.queue.appointment.service.AppointmentCheckInService;
import com.gov.queue.appointment.service.AppointmentService;
import com.gov.queue.common.result.Result;
import com.gov.queue.domain.appointment.entity.Appointment;
import com.gov.queue.domain.appointment.entity.AppointmentSlot;
import com.gov.queue.domain.queue.entity.Ticket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "预约管理")
@RestController
@RequestMapping("/api/appointment")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AppointmentCheckInService appointmentCheckInService;

    @Operation(summary = "创建预约")
    @PostMapping
    public Result<Appointment> create(@Valid @RequestBody CreateAppointmentRequest request) {
        return Result.success(appointmentService.createAppointment(request));
    }

    @Operation(summary = "取消预约")
    @PostMapping("/{id}/cancel")
    public Result<Appointment> cancel(@PathVariable Long id) {
        return Result.success(appointmentService.cancelAppointment(id));
    }

    @Operation(summary = "预约详情")
    @GetMapping("/{id}")
    public Result<Appointment> getById(@PathVariable Long id) {
        return Result.success(appointmentService.getAppointment(id));
    }

    @Operation(summary = "核销预约并取号")
    @PostMapping("/{id}/check-in")
    public Result<Ticket> checkIn(@PathVariable Long id) {
        return Result.success(appointmentCheckInService.checkInAndFetchTicket(id));
    }

    @Operation(summary = "查询用户预约列表")
    @GetMapping("/list")
    public Result<List<Appointment>> list(@RequestParam String customerPhone,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(appointmentService.listByCustomer(customerPhone, date));
    }

    @Operation(summary = "查询可用预约时段")
    @GetMapping("/slots")
    public Result<List<AppointmentSlot>> listSlots(@RequestParam Long hallId,
                                                @RequestParam Long bizId,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(appointmentService.listAvailableSlots(hallId, bizId, date));
    }

    @Operation(summary = "标记爽约（定时任务或手动触发）")
    @PostMapping("/{id}/no-show")
    public Result<Void> markNoShow(@PathVariable Long id) {
        appointmentService.markNoShow(id);
        return Result.success();
    }
}
