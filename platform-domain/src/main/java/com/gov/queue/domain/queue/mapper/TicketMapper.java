package com.gov.queue.domain.queue.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.queue.domain.queue.entity.Ticket;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TicketMapper extends BaseMapper<Ticket> {

    @Select("SELECT COALESCE(MAX(sequence), 0) FROM gqp_ticket WHERE biz_id = #{bizId} AND DATE(fetch_time) = CURDATE()")
    Long getMaxSequenceOfDay(@Param("bizId") Long bizId);
}
