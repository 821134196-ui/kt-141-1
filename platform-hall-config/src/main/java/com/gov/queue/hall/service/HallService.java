package com.gov.queue.hall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.hall.entity.ServiceHall;
import com.gov.queue.domain.hall.mapper.ServiceHallMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HallService extends ServiceImpl<ServiceHallMapper, ServiceHall> {

    public ServiceHall create(ServiceHall hall) {
        ServiceHall exists = getOne(new LambdaQueryWrapper<ServiceHall>().eq(ServiceHall::getHallCode, hall.getHallCode()));
        if (exists != null) {
            throw new BizException("大厅编码已存在");
        }
        hall.setCreatedAt(LocalDateTime.now());
        hall.setUpdatedAt(LocalDateTime.now());
        save(hall);
        return hall;
    }

    public ServiceHall update(ServiceHall hall) {
        ServiceHall entity = getById(hall.getId());
        if (entity == null) {
            throw new BizException("大厅不存在");
        }
        hall.setUpdatedAt(LocalDateTime.now());
        updateById(hall);
        return getById(hall.getId());
    }

    public List<ServiceHall> listByStatus(Integer status) {
        LambdaQueryWrapper<ServiceHall> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(ServiceHall::getStatus, status);
        }
        wrapper.orderByDesc(ServiceHall::getCreatedAt);
        return list(wrapper);
    }
}
