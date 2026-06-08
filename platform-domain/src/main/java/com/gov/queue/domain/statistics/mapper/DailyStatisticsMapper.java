package com.gov.queue.domain.statistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.queue.domain.statistics.entity.DailyStatistics;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DailyStatisticsMapper extends BaseMapper<DailyStatistics> {
}
