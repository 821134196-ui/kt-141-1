package com.gov.queue.domain.call.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.queue.domain.call.entity.CallRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CallRecordMapper extends BaseMapper<CallRecord> {
}
