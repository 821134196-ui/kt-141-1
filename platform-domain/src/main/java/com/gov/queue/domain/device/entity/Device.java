package com.gov.queue.domain.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gqp_device")
public class Device {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Long floorId;

    private Long windowId;

    private String deviceCode;

    private String deviceName;

    private Integer deviceType;

    private String ipAddress;

    private String macAddress;

    private String manufacturer;

    private String model;

    private Integer status;

    private LocalDateTime lastHeartbeat;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
