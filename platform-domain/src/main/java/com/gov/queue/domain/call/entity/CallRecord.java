package com.gov.queue.domain.call.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_call_record")
public class CallRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long ticketId;

    private String ticketNo;

    private String displayNo;

    private Long hallId;

    private Long windowId;

    private String windowNo;

    private Long staffId;

    private String staffName;

    private Integer callType;

    private Integer callCount;

    private LocalDateTime callTime;
}
