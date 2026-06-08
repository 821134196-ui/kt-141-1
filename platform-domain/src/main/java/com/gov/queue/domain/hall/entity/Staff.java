package com.gov.queue.domain.hall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_staff")
public class Staff {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private String staffNo;

    private String staffName;

    private String phone;

    private String idCardNo;

    private String position;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
