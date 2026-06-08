package com.gov.queue.domain.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.queue.domain.device.entity.Device;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeviceMapper extends BaseMapper<Device> {
}
