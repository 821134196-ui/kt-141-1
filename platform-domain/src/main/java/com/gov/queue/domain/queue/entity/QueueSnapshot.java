package com.gov.queue.domain.queue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("gqp_queue_snapshot")
public class QueueSnapshot {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Long bizId;

    private LocalDate statDate;

    private Integer waitingCount;

    private Integer processingCount;

    private Integer completedCount;

    private Integer passedCount;

    private Integer avgWaitMinutes;

    private LocalDateTime snapshotTime;
}
