package com.gov.queue.hall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.hall.entity.BusinessType;
import com.gov.queue.domain.hall.mapper.BusinessTypeMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BusinessTypeService extends ServiceImpl<BusinessTypeMapper, BusinessType> {

    public BusinessType create(BusinessType biz) {
        BusinessType exists = getOne(new LambdaQueryWrapper<BusinessType>()
                .eq(BusinessType::getHallId, biz.getHallId())
                .eq(BusinessType::getBizCode, biz.getBizCode()));
        if (exists != null) {
            throw new BizException("业务编码在该大厅已存在");
        }
        biz.setCreatedAt(LocalDateTime.now());
        biz.setUpdatedAt(LocalDateTime.now());
        save(biz);
        return biz;
    }

    public BusinessType update(BusinessType biz) {
        BusinessType entity = getById(biz.getId());
        if (entity == null) {
            throw new BizException("业务类型不存在");
        }
        biz.setUpdatedAt(LocalDateTime.now());
        updateById(biz);
        return getById(biz.getId());
    }

    public List<BusinessType> listByHall(Long hallId, Integer status) {
        LambdaQueryWrapper<BusinessType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusinessType::getHallId, hallId);
        if (status != null) {
            wrapper.eq(BusinessType::getStatus, status);
        }
        wrapper.orderByAsc(BusinessType::getCategory, BusinessType::getBizCode);
        return list(wrapper);
    }
}
