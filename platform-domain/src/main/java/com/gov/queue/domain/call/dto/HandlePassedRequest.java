package com.gov.queue.domain.call.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "过号处理请求")
public class HandlePassedRequest {

    @Schema(description = "票号ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "票号ID不能为空")
    private Long ticketId;

    @Schema(description = "处理方式 1-顺延至队尾 2-重新插入当前位置后3位 3-重新取号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "处理方式不能为空")
    private Integer handleType;

    @Schema(description = "窗口ID")
    private Long windowId;
}
