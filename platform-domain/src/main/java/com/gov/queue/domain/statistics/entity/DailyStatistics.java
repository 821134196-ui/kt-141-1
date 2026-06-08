package com.gov.queue.domain.statistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("gqp_daily_statistics")
public class DailyStatistics {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Long bizId;

    private Long windowId;

    private LocalDate statDate;

    private Integer totalIssued;

    private Integer onsiteIssued;

    private Integer appointmentIssued;

    private Integer vipIssued;

    private Integer completedCount;

    private Integer passedCount;

    private Integer cancelledCount;

    private Integer avgWaitMinutes;

    private Integer avgHandleMinutes;

    private Integer maxWaitMinutes;

    private Integer peakHour;
}
