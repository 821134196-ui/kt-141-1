package com.gov.queue.domain.hall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_service_hall")
public class ServiceHall {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String hallCode;

    private String hallName;

    private String address;

    private String regionCode;

    private String contactPhone;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
