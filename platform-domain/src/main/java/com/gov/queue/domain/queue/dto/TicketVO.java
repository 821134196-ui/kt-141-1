package com.gov.queue.domain.queue.dto;

import com.gov.queue.common.enums.TicketStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "排队号详情")
public class TicketVO {

    @Schema(description = "排队号ID")
    private Long id;

    @Schema(description = "票号")
    private String ticketNo;

    @Schema(description = "显示号码")
    private String displayNo;

    @Schema(description = "大厅ID")
    private Long hallId;

    @Schema(description = "业务类型ID")
    private Long bizId;

    @Schema(description = "业务编码")
    private String bizCode;

    @Schema(description = "业务名称")
    private String bizName;

    @Schema(description = "窗口ID")
    private Long windowId;

    @Schema(description = "窗口号")
    private String windowNo;

    @Schema(description = "取号来源")
    private Integer source;

    @Schema(description = "来源描述")
    private String sourceDesc;

    @Schema(description = "优先级分数")
    private Integer priority;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "排队序号")
    private Integer sequence;

    @Schema(description = "前面还有多少人")
    private Integer aheadCount;

    @Schema(description = "预计等候时长（分钟）")
    private Integer estimatedWaitMinutes;

    @Schema(description = "客户姓名")
    private String customerName;

    @Schema(description = "客户手机号")
    private String customerPhone;

    @Schema(description = "取号时间")
    private LocalDateTime fetchTime;

    @Schema(description = "首次叫号时间")
    private LocalDateTime firstCallTime;
}
