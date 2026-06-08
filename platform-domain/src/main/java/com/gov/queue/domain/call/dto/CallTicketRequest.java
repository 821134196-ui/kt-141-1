package com.gov.queue.domain.call.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "叫号请求")
public class CallTicketRequest {

    @Schema(description = "窗口ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "窗口ID不能为空")
    private Long windowId;

    @Schema(description = "工作人员ID")
    private Long staffId;

    @Schema(description = "叫号类型 1-顺序叫号 2-指定票号叫号 3-重新叫号")
    private Integer callType = 1;

    @Schema(description = "指定票号ID，callType=2时必填")
    private Long ticketId;
}
