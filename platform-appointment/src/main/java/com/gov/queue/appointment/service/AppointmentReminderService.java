package com.gov.queue.appointment.service;

import com.gov.queue.common.enums.AppointmentStatusEnum;
import com.gov.queue.domain.appointment.entity.Appointment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentReminderService {

    public Map<String, Object> buildReminderContent(Appointment appointment) {
        Map<String, Object> content = new HashMap<>();
        content.put("appointmentNo", appointment.getAppointmentNo());
        content.put("customerName", appointment.getCustomerName());
        content.put("bizName", appointment.getBizName());
        content.put("appointmentDate", appointment.getAppointmentDate());
        content.put("startTime", appointment.getStartTime());
        content.put("endTime", appointment.getEndTime());
        content.put("timestamp", LocalDateTime.now());
        return content;
    }

    public String buildSmsText(Appointment appointment) {
        return String.format("【政务服务】尊敬的%s，您预约的%s业务将于%s %s-%s办理，请提前15分钟到达大厅取号。",
                appointment.getCustomerName(),
                appointment.getBizName(),
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getEndTime());
    }

    public void sendReminder(Appointment appointment, String channel) {
        log.info("发送预约提醒: channel={}, phone={}, appointmentNo={}",
                channel, appointment.getCustomerPhone(), appointment.getAppointmentNo());
    }

    public Map<String, Object> buildInApp占位(Appointment appointment) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("type", "APPOINTMENT_REMINDER");
        msg.put("title", "预约即将开始提醒");
        msg.put("content", buildSmsText(appointment));
        msg.put("payload", buildReminderContent(appointment));
        return msg;
    }
}
