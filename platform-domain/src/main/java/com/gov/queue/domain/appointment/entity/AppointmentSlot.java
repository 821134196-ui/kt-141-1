package com.gov.queue.domain.appointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@TableName("gqp_appointment_slot")
public class AppointmentSlot {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Long bizId;

    private Long windowId;

    private LocalDate slotDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private Integer totalCapacity;

    private Integer reservedCount;

    private Integer onsiteReserved;

    private Integer status;
}
