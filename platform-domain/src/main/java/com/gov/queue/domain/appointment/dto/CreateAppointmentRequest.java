package com.gov.queue.domain.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Schema(description = "创建预约请求")
public class CreateAppointmentRequest {

    @Schema(description = "大厅ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "大厅ID不能为空")
    private Long hallId;

    @Schema(description = "业务类型ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "业务类型不能为空")
    private Long bizId;

    @Schema(description = "指定窗口ID（可选，不指定则按业务分配）")
    private Long windowId;

    @Schema(description = "预约日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "预约日期不能为空")
    private LocalDate appointmentDate;

    @Schema(description = "预约开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "预约开始时间不能为空")
    private LocalTime startTime;

    @Schema(description = "预约结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "预约结束时间不能为空")
    private LocalTime endTime;

    @Schema(description = "客户姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "客户姓名不能为空")
    private String customerName;

    @Schema(description = "客户手机号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "客户手机号不能为空")
    private String customerPhone;

    @Schema(description = "客户身份证号")
    private String customerIdCard;

    @Schema(description = "备注")
    private String remark;
}
