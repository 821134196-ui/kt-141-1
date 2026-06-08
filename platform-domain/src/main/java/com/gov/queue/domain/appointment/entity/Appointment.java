package com.gov.queue.domain.appointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("gqp_appointment")
public class Appointment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String appointmentNo;

    private Long hallId;

    private Long bizId;

    private String bizCode;

    private String bizName;

    private Long windowId;

    private Long customerId;

    private String customerName;

    private String customerPhone;

    private String customerIdCard;

    private LocalDate appointmentDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private Integer status;

    private Long ticketId;

    private LocalDateTime checkInTime;

    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
