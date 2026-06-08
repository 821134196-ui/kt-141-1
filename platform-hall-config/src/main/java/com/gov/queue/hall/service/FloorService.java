package com.gov.queue.hall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.hall.entity.HallFloor;
import com.gov.queue.domain.hall.mapper.HallFloorMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FloorService extends ServiceImpl<HallFloorMapper, HallFloor> {

    public HallFloor create(HallFloor floor) {
        HallFloor exists = getOne(new LambdaQueryWrapper<HallFloor>()
                .eq(HallFloor::getHallId, floor.getHallId())
                .eq(HallFloor::getFloorNo, floor.getFloorNo()));
        if (exists != null) {
            throw new BizException("该大厅楼层号已存在");
        }
        floor.setCreatedAt(LocalDateTime.now());
        floor.setUpdatedAt(LocalDateTime.now());
        save(floor);
        return floor;
    }

    public List<HallFloor> listByHall(Long hallId) {
        return list(new LambdaQueryWrapper<HallFloor>()
                .eq(HallFloor::getHallId, hallId)
                .orderByAsc(HallFloor::getFloorNo));
    }
}
