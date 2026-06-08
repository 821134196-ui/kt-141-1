package com.gov.queue.domain.queue.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "当前等候队列视图")
public class WaitingQueueVO {

    @Schema(description = "业务ID")
    private Long bizId;

    @Schema(description = "业务名称")
    private String bizName;

    @Schema(description = "等候人数")
    private Integer waitingCount;

    @Schema(description = "办理中人数")
    private Integer processingCount;

    @Schema(description = "已叫号人数")
    private Integer calledCount;

    @Schema(description = "平均等候时长（分钟）")
    private Integer avgWaitMinutes;

    @Schema(description = "等候列表（按优先级排序）")
    private List<TicketVO> waitingList;

    @Schema(description = "当前办理中列表")
    private List<TicketVO> processingList;
}
