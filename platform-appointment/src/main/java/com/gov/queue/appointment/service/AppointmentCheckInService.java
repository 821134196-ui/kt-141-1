package com.gov.queue.appointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.queue.appointment.dto.CreateAppointmentRequest;
import com.gov.queue.common.enums.AppointmentStatusEnum;
import com.gov.queue.common.enums.TicketSourceEnum;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.appointment.entity.Appointment;
import com.gov.queue.domain.queue.dto.FetchTicketRequest;
import com.gov.queue.domain.queue.entity.Ticket;
import com.gov.queue.queue.engine.TicketFetchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentCheckInService {

    private final AppointmentService appointmentService;
    private final TicketFetchService ticketFetchService;

    @Transactional(rollbackFor = Exception.class)
    public Ticket checkInAndFetchTicket(Long appointmentId) {
        Appointment appointment = appointmentService.getAppointment(appointmentId);

        if (!AppointmentStatusEnum.PENDING.getCode().equals(appointment.getStatus())) {
            throw new BizException("该预约状态不可核销");
        }

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        if (!appointment.getAppointmentDate().isEqual(today)) {
            throw new BizException("只能核销日期不符，预约日期为 " + appointment.getAppointmentDate());
        }

        LocalTime allowStart = appointment.getStartTime().minusMinutes(30);
        LocalTime allowEnd = appointment.getEndTime().plusMinutes(15);
        if (now.isBefore(allowStart)) {
            throw new BizException("未到核销时间，请在预约开始前30分钟内来核销");
        }
        if (now.isAfter(allowEnd)) {
            appointmentService.markNoShow(appointmentId);
            throw new BizException("已过核销时间，记为爽约");
        }

        FetchTicketRequest request = new FetchTicketRequest();
        request.setHallId(appointment.getHallId());
        request.setBizId(appointment.getBizId());
        request.setSource(TicketSourceEnum.APPOINTMENT.getCode());
        request.setPriorityLevel(10);
        request.setCustomerName(appointment.getCustomerName());
        request.setCustomerPhone(appointment.getCustomerPhone());
        request.setCustomerIdCard(appointment.getCustomerIdCard());
        request.setAppointmentId(appointmentId);

        Ticket ticket = ticketFetchService.fetchTicket(request);
        appointmentService.markAppointmentCheckedIn(appointmentId, ticket.getId());

        log.info("预约核销取号成功: appointmentNo={}, ticketId={}, displayNo={}",
                appointment.getAppointmentNo(), ticket.getId(), ticket.getDisplayNo());
        return ticket;
    }
}
