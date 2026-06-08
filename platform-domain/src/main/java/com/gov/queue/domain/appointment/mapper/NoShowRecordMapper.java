package com.gov.queue.domain.appointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.queue.domain.appointment.entity.NoShowRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NoShowRecordMapper extends BaseMapper<NoShowRecord> {
}
