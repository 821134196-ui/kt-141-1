package com.gov.queue.domain.queue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("gqp_daily_sequence")
public class DailySequence {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Long bizId;

    private LocalDate statDate;

    private Long currentSeq;

    private Long onsiteSeq;

    private Long appointmentSeq;

    private Long vipSeq;
}
