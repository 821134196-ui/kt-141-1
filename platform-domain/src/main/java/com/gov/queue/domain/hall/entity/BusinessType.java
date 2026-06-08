package com.gov.queue.domain.hall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_business_type")
public class BusinessType {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String bizCode;

    private String bizName;

    private Long hallId;

    private String category;

    private Integer avgHandleMinutes;

    private String description;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
