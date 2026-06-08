package com.gov.queue.domain.appointment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_no_show_record")
public class NoShowRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long customerId;

    private String customerPhone;

    private Long appointmentId;

    private Long hallId;

    private Integer noShowCount;

    private LocalDateTime lastNoShowTime;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
