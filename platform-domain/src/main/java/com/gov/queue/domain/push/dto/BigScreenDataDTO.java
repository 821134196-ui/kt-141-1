package com.gov.queue.domain.push.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "大屏叫号数据契约")
public class BigScreenDataDTO {

    @Schema(description = "大厅ID")
    private Long hallId;

    @Schema(description = "大厅名称")
    private String hallName;

    @Schema(description = "数据生成时间")
    private LocalDateTime timestamp;

    @Schema(description = "今日取号总数")
    private Integer todayTotalIssued;

    @Schema(description = "今日已完成数")
    private Integer todayCompleted;

    @Schema(description = "当前等候总数")
    private Integer currentWaiting;

    @Schema(description = "当前办理中数")
    private Integer currentProcessing;

    @Schema(description = "最新叫号列表（最近5条）")
    private List<ScreenCallItem> latestCalls;

    @Schema(description = "各业务队列概览")
    private List<ScreenBizQueueItem> bizQueueOverview;

    @Schema(description = "各窗口状态")
    private List<ScreenWindowStatus> windowStatusList;

    @Data
    @Schema(description = "大屏叫号条目")
    public static class ScreenCallItem {
        @Schema(description = "显示号码")
        private String displayNo;
        @Schema(description = "业务名称")
        private String bizName;
        @Schema(description = "窗口号")
        private String windowNo;
        @Schema(description = "叫号时间")
        private LocalDateTime callTime;
        @Schema(description = "语音播报文本")
        private String voiceText;
    }

    @Data
    @Schema(description = "大屏业务队列条目")
    public static class ScreenBizQueueItem {
        @Schema(description = "业务ID")
        private Long bizId;
        @Schema(description = "业务名称")
        private String bizName;
        @Schema(description = "等候人数")
        private Integer waitingCount;
        @Schema(description = "预计等候时长（分钟）")
        private Integer estimatedWaitMinutes;
    }

    @Data
    @Schema(description = "大屏窗口状态")
    public static class ScreenWindowStatus {
        @Schema(description = "窗口ID")
        private Long windowId;
        @Schema(description = "窗口号")
        private String windowNo;
        @Schema(description = "窗口名称")
        private String windowName;
        @Schema(description = "工作人员姓名")
        private String staffName;
        @Schema(description = "窗口状态 1-开放 2-暂停 0-关闭")
        private Integer status;
        @Schema(description = "当前办理票号")
        private String currentDisplayNo;
    }
}
