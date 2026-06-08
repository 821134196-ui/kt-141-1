package com.gov.queue.domain.hall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_service_window")
public class ServiceWindow {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Long floorId;

    private String windowCode;

    private String windowName;

    private String windowNo;

    private Long bindBizId;

    private Long staffId;

    private String staffName;

    private Integer status;

    private String remark;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
