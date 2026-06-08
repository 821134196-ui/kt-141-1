package com.gov.queue.domain.hall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_window_biz_rlt")
public class WindowBizRelation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long windowId;

    private Long bizId;

    private Integer priority;

    private LocalDateTime createdAt;
}
