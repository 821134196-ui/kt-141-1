package com.gov.queue.domain.queue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.queue.domain.queue.entity.QueueSnapshot;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QueueSnapshotMapper extends BaseMapper<QueueSnapshot> {
}
