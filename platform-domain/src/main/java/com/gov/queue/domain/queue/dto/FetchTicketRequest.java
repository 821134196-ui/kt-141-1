package com.gov.queue.domain.queue.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "现场取号请求")
public class FetchTicketRequest {

    @Schema(description = "大厅ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "大厅ID不能为空")
    private Long hallId;

    @Schema(description = "业务类型ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "业务类型不能为空")
    private Long bizId;

    @Schema(description = "取号来源 1-现场 2-预约 3-VIP 4-绿色通道")
    private Integer source = 1;

    @Schema(description = "优先级等级 0-普通 10-预约 20-军人 30-老人 40-残疾 50-VIP")
    private Integer priorityLevel = 0;

    @Schema(description = "客户姓名")
    private String customerName;

    @Schema(description = "客户手机号")
    private String customerPhone;

    @Schema(description = "客户身份证号")
    private String customerIdCard;

    @Schema(description = "关联预约ID，预约取号时填写")
    private Long appointmentId;
}
