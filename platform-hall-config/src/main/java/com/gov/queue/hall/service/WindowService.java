package com.gov.queue.hall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.queue.common.enums.WindowStatusEnum;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.hall.entity.ServiceWindow;
import com.gov.queue.domain.hall.entity.WindowBizRelation;
import com.gov.queue.domain.hall.mapper.ServiceWindowMapper;
import com.gov.queue.domain.hall.mapper.WindowBizRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WindowService extends ServiceImpl<ServiceWindowMapper, ServiceWindow> {

    private final WindowBizRelationMapper windowBizRelationMapper;

    public ServiceWindow create(ServiceWindow window) {
        ServiceWindow exists = getOne(new LambdaQueryWrapper<ServiceWindow>()
                .eq(ServiceWindow::getHallId, window.getHallId())
                .eq(ServiceWindow::getWindowCode, window.getWindowCode()));
        if (exists != null) {
            throw new BizException("窗口编码在该大厅已存在");
        }
        if (window.getStatus() == null) {
            window.setStatus(WindowStatusEnum.CLOSED.getCode());
        }
        window.setCreatedAt(LocalDateTime.now());
        window.setUpdatedAt(LocalDateTime.now());
        save(window);
        return window;
    }

    public ServiceWindow update(ServiceWindow window) {
        ServiceWindow entity = getById(window.getId());
        if (entity == null) {
            throw new BizException("窗口不存在");
        }
        window.setUpdatedAt(LocalDateTime.now());
        updateById(window);
        return getById(window.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long windowId, WindowStatusEnum status) {
        ServiceWindow window = getById(windowId);
        if (window == null) {
            throw new BizException("窗口不存在");
        }
        window.setStatus(status.getCode());
        window.setUpdatedAt(LocalDateTime.now());
        updateById(window);
    }

    @Transactional(rollbackFor = Exception.class)
    public void bindStaff(Long windowId, Long staffId, String staffName) {
        ServiceWindow window = getById(windowId);
        if (window == null) {
            throw new BizException("窗口不存在");
        }
        window.setStaffId(staffId);
        window.setStaffName(staffName);
        window.setUpdatedAt(LocalDateTime.now());
        updateById(window);
    }

    @Transactional(rollbackFor = Exception.class)
    public void bindBusiness(Long windowId, List<Long> bizIds) {
        windowBizRelationMapper.delete(new LambdaQueryWrapper<WindowBizRelation>()
                .eq(WindowBizRelation::getWindowId, windowId));
        if (bizIds != null && !bizIds.isEmpty()) {
            int priority = 0;
            for (Long bizId : bizIds) {
                WindowBizRelation rlt = new WindowBizRelation();
                rlt.setWindowId(windowId);
                rlt.setBizId(bizId);
                rlt.setPriority(++priority);
                rlt.setCreatedAt(LocalDateTime.now());
                windowBizRelationMapper.insert(rlt);
            }
        }
    }

    public List<ServiceWindow> listByHall(Long hallId, Long floorId, Integer status) {
        LambdaQueryWrapper<ServiceWindow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceWindow::getHallId, hallId);
        if (floorId != null) {
            wrapper.eq(ServiceWindow::getFloorId, floorId);
        }
        if (status != null) {
            wrapper.eq(ServiceWindow::getStatus, status);
        }
        wrapper.orderByAsc(ServiceWindow::getWindowNo);
        return list(wrapper);
    }

    public List<Long> listBizIdsByWindow(Long windowId) {
        return windowBizRelationMapper.selectList(new LambdaQueryWrapper<WindowBizRelation>()
                        .eq(WindowBizRelation::getWindowId, windowId)
                        .orderByAsc(WindowBizRelation::getPriority))
                .stream()
                .map(WindowBizRelation::getBizId)
                .toList();
    }
}
