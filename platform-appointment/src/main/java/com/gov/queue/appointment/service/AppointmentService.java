package com.gov.queue.appointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.queue.appointment.dto.CreateAppointmentRequest;
import com.gov.queue.common.enums.AppointmentStatusEnum;
import com.gov.queue.common.exception.BizException;
import com.gov.queue.domain.appointment.entity.Appointment;
import com.gov.queue.domain.appointment.entity.AppointmentSlot;
import com.gov.queue.domain.appointment.entity.NoShowRecord;
import com.gov.queue.domain.appointment.mapper.AppointmentMapper;
import com.gov.queue.domain.appointment.mapper.AppointmentSlotMapper;
import com.gov.queue.domain.appointment.mapper.NoShowRecordMapper;
import com.gov.queue.domain.hall.entity.BusinessType;
import com.gov.queue.hall.service.BusinessTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final AppointmentSlotMapper appointmentSlotMapper;
    private final NoShowRecordMapper noShowRecordMapper;
    private final BusinessTypeService businessTypeService;
    private final RedissonClient redissonClient;

    private static final int DEFAULT_CAPACITY = 10;
    private static final int LOCK_WAIT_SECONDS = 5;
    private static final int LOCK_LEASE_SECONDS = 30;

    @Transactional(rollbackFor = Exception.class)
    public Appointment createAppointment(CreateAppointmentRequest request) {
        BusinessType biz = businessTypeService.getById(request.getBizId());
        if (biz == null) {
            throw new BizException("业务类型不存在");
        }

        String lockKey = buildSlotLockKey(request.getHallId(), request.getBizId(),
                request.getAppointmentDate(), request.getStartTime());
        RLock lock = redissonClient.getFairLock(lockKey);
        try {
            boolean locked = lock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_SECONDS, TimeUnit.SECONDS);
            if (!locked) {
                throw new BizException("预约繁忙，请稍后再试");
            }
            try {
                AppointmentSlot slot = acquireSlot(request);
                if (slot.getReservedCount() >= slot.getTotalCapacity()) {
                    throw new BizException("该时段预约已满");
                }

                Appointment appointment = new Appointment();
                appointment.setAppointmentNo("AP" + System.currentTimeMillis() +
                        UUID.randomUUID().toString().substring(0, 4).toUpperCase();
                appointment.setHallId(request.getHallId());
                appointment.setBizId(request.getBizId());
                appointment.setBizCode(biz.getBizCode());
                appointment.setBizName(biz.getBizName());
                appointment.setWindowId(request.getWindowId());
                appointment.setCustomerName(request.getCustomerName());
                appointment.setCustomerPhone(request.getCustomerPhone());
                appointment.setCustomerIdCard(request.getCustomerIdCard());
                appointment.setAppointmentDate(request.getAppointmentDate());
                appointment.setStartTime(request.getStartTime());
                appointment.setEndTime(request.getEndTime());
                appointment.setStatus(AppointmentStatusEnum.PENDING.getCode());
                appointment.setRemark(request.getRemark());
                appointment.setCreatedAt(LocalDateTime.now());
                appointment.setUpdatedAt(LocalDateTime.now());
                appointmentMapper.insert(appointment);

                slot.setReservedCount(slot.getReservedCount() + 1);
                appointmentSlotMapper.updateById(slot);

                log.info("预约创建成功: appointmentNo={}, bizId={}, slotId={}",
                        appointment.getAppointmentNo(), request.getBizId(), slot.getId());
                return appointment;
            } finally {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException("预约被中断");
        }
    }

    private AppointmentSlot acquireSlot(CreateAppointmentRequest request) {
        LambdaQueryWrapper<AppointmentSlot> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentSlot::getHallId, request.getHallId())
                .eq(AppointmentSlot::getBizId, request.getBizId())
                .eq(request.getWindowId() != null, AppointmentSlot::getWindowId, request.getWindowId())
                .eq(AppointmentSlot::getSlotDate, request.getAppointmentDate())
                .eq(AppointmentSlot::getStartTime, request.getStartTime())
                .eq(AppointmentSlot::getEndTime, request.getEndTime());
        AppointmentSlot slot = appointmentSlotMapper.selectOne(wrapper);

        if (slot == null) {
            slot = new AppointmentSlot();
            slot.setHallId(request.getHallId());
            slot.setBizId(request.getBizId());
            slot.setWindowId(request.getWindowId());
            slot.setSlotDate(request.getAppointmentDate());
            slot.setStartTime(request.getStartTime());
            slot.setEndTime(request.getEndTime());
            slot.setTotalCapacity(DEFAULT_CAPACITY);
            slot.setReservedCount(0);
            slot.setOnsiteReserved(0);
            slot.setStatus(1);
            appointmentSlotMapper.insert(slot);
        }
        return slot;
    }

    @Transactional(rollbackFor = Exception.class)
    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appointment = getAppointment(appointmentId);
        if (!AppointmentStatusEnum.PENDING.getCode().equals(appointment.getStatus())) {
            throw new BizException("只有待核销状态的预约才能取消");
        }

        appointment.setStatus(AppointmentStatusEnum.CANCELLED.getCode());
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentMapper.updateById(appointment);

        releaseSlot(appointment);
        log.info("预约取消: appointmentNo={}", appointment.getAppointmentNo());
        return appointment;
    }

    private void releaseSlot(Appointment appointment) {
        AppointmentSlot slot = findSlot(appointment);
        if (slot != null && slot.getReservedCount() > 0) {
            slot.setReservedCount(slot.getReservedCount() - 1);
            appointmentSlotMapper.updateById(slot);
        }
    }

    private AppointmentSlot findSlot(Appointment appointment) {
        return appointmentSlotMapper.selectOne(new LambdaQueryWrapper<AppointmentSlot>()
                .eq(AppointmentSlot::getHallId, appointment.getHallId())
                .eq(AppointmentSlot::getBizId, appointment.getBizId())
                .eq(AppointmentSlot::getSlotDate, appointment.getAppointmentDate())
                .eq(AppointmentSlot::getStartTime, appointment.getStartTime())
                .eq(AppointmentSlot::getEndTime, appointment.getEndTime()));
    }

    @Transactional(rollbackFor = Exception.class)
    public Long checkInAppointment(Long appointmentId) {
        return appointmentId;
    }

    @Transactional(rollbackFor = Exception.class)
    public void markAppointmentCheckedIn(Long appointmentId, Long ticketId) {
        Appointment appointment = getAppointment(appointmentId);
        appointment.setStatus(AppointmentStatusEnum.CHECKED_IN.getCode());
        appointment.setTicketId(ticketId);
        appointment.setCheckInTime(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentMapper.updateById(appointment);
        log.info("预约已核销取号: appointmentNo={}, ticketId={}", appointment.getAppointmentNo(), ticketId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markNoShow(Long appointmentId) {
        Appointment appointment = getAppointment(appointmentId);
        appointment.setStatus(AppointmentStatusEnum.NO_SHOW.getCode());
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentMapper.updateById(appointment);

        LambdaQueryWrapper<NoShowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NoShowRecord::getCustomerPhone, appointment.getCustomerPhone());
        NoShowRecord record = noShowRecordMapper.selectOne(wrapper);
        if (record == null) {
            record = new NoShowRecord();
            record.setCustomerPhone(appointment.getCustomerPhone());
            record.setAppointmentId(appointmentId);
            record.setHallId(appointment.getHallId());
            record.setNoShowCount(1);
            record.setLastNoShowTime(LocalDateTime.now());
            record.setCreatedAt(LocalDateTime.now());
            record.setUpdatedAt(LocalDateTime.now());
            noShowRecordMapper.insert(record);
        } else {
            record.setNoShowCount(record.getNoShowCount() + 1);
            record.setLastNoShowTime(LocalDateTime.now());
            record.setUpdatedAt(LocalDateTime.now());
            noShowRecordMapper.updateById(record);
        }
        releaseSlot(appointment);
        log.warn("标记爽约: appointmentNo={}, phone={}, totalNoShow={}",
                appointment.getAppointmentNo(), appointment.getCustomerPhone(), record.getNoShowCount());
    }

    public Appointment getAppointment(Long appointmentId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BizException("预约不存在");
        }
        return appointment;
    }

    public java.util.List<Appointment> listByCustomer(String customerPhone, LocalDate date) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getCustomerPhone, customerPhone);
        if (date != null) {
            wrapper.eq(Appointment::getAppointmentDate, date);
        }
        wrapper.orderByDesc(Appointment::getCreatedAt);
        return appointmentMapper.selectList(wrapper);
    }

    public java.util.List<AppointmentSlot> listAvailableSlots(Long hallId, Long bizId, LocalDate date) {
        return appointmentSlotMapper.selectList(new LambdaQueryWrapper<AppointmentSlot>()
                .eq(AppointmentSlot::getHallId, hallId)
                .eq(AppointmentSlot::getBizId, bizId)
                .eq(AppointmentSlot::getSlotDate, date)
                .gt(AppointmentSlot::getReservedCount, 0)
                .apply("reserved_count < total_capacity")
                .orderByAsc(AppointmentSlot::getStartTime));
    }

    private String buildSlotLockKey(Long hallId, Long bizId, LocalDate date, LocalTime time) {
        return "appt:slot:" + hallId + ":" + bizId + ":" +
                date.format(DateTimeFormatter.ISO_LOCAL_DATE) + ":" +
                time.format(DateTimeFormatter.ISO_LOCAL_TIME);
    }
}
