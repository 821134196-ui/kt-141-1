package com.gov.queue.domain.call.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "转移窗口请求")
public class TransferWindowRequest {

    @Schema(description = "票号ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "票号ID不能为空")
    private Long ticketId;

    @Schema(description = "目标窗口ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "目标窗口ID不能为空")
    private Long targetWindowId;

    @Schema(description = "原窗口ID")
    private Long fromWindowId;

    @Schema(description = "转移原因")
    private String reason;
}
