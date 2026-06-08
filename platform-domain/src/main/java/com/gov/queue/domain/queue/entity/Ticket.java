package com.gov.queue.domain.queue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_ticket")
public class Ticket {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String ticketNo;

    private String displayNo;

    private Long hallId;

    private Long bizId;

    private String bizCode;

    private String bizName;

    private Long windowId;

    private String windowNo;

    private Long appointmentId;

    private Integer source;

    private Integer priority;

    private Integer priorityLevel;

    private Integer status;

    private Integer sequence;

    private String customerName;

    private String customerPhone;

    private String customerIdCard;

    private Integer passedCount;

    private Long transferFromWindowId;

    private LocalDateTime fetchTime;

    private LocalDateTime firstCallTime;

    private LocalDateTime lastCallTime;

    private LocalDateTime startProcessTime;

    private LocalDateTime completeTime;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
