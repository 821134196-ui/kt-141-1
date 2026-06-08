package com.gov.queue.hall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.hall.entity.Staff;
import com.gov.queue.domain.hall.mapper.StaffMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StaffService extends ServiceImpl<StaffMapper, Staff> {

    public Staff create(Staff staff) {
        Staff exists = getOne(new LambdaQueryWrapper<Staff>()
                .eq(Staff::getHallId, staff.getHallId())
                .eq(Staff::getStaffNo, staff.getStaffNo()));
        if (exists != null) {
            throw new BizException("工号在该大厅已存在");
        }
        staff.setCreatedAt(LocalDateTime.now());
        staff.setUpdatedAt(LocalDateTime.now());
        save(staff);
        return staff;
    }

    public List<Staff> listByHall(Long hallId, Integer status) {
        LambdaQueryWrapper<Staff> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Staff::getHallId, hallId);
        if (status != null) {
            wrapper.eq(Staff::getStatus, status);
        }
        wrapper.orderByAsc(Staff::getStaffNo);
        return list(wrapper);
    }
}
