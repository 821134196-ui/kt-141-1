package com.gov.queue.domain.hall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_hall_floor")
public class HallFloor {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Integer floorNo;

    private String floorName;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
