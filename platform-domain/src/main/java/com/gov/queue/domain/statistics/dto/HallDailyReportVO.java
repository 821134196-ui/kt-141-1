package com.gov.queue.domain.statistics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "大厅日报统计")
public class HallDailyReportVO {

    @Schema(description = "大厅ID")
    private Long hallId;

    @Schema(description = "大厅名称")
    private String hallName;

    @Schema(description = "统计日期")
    private LocalDate statDate;

    @Schema(description = "取号总数")
    private Integer totalIssued;

    @Schema(description = "现场取号数")
    private Integer onsiteIssued;

    @Schema(description = "预约取号数")
    private Integer appointmentIssued;

    @Schema(description = "VIP取号数")
    private Integer vipIssued;

    @Schema(description = "已完成数")
    private Integer completedCount;

    @Schema(description = "过号数")
    private Integer passedCount;

    @Schema(description = "取消数")
    private Integer cancelledCount;

    @Schema(description = "平均等候时长（分钟）")
    private Integer avgWaitMinutes;

    @Schema(description = "平均办理时长（分钟）")
    private Integer avgHandleMinutes;

    @Schema(description = "最长等候时长（分钟）")
    private Integer maxWaitMinutes;

    @Schema(description = "高峰时段（小时0-23）")
    private Integer peakHour;

    @Schema(description = "各业务统计")
    private List<BizStatItem> bizStats;

    @Schema(description = "各窗口效率统计")
    private List<WindowEfficiencyItem> windowEfficiencies;

    @Schema(description = "各时段取号分布")
    private List<HourDistributionItem> hourDistribution;

    @Data
    @Schema(description = "业务统计条目")
    public static class BizStatItem {
        private Long bizId;
        private String bizName;
        private Integer issuedCount;
        private Integer completedCount;
        private Integer avgWaitMinutes;
        private Integer avgHandleMinutes;
    }

    @Data
    @Schema(description = "窗口效率条目")
    public static class WindowEfficiencyItem {
        private Long windowId;
        private String windowNo;
        private String staffName;
        private Integer handledCount;
        private Integer avgHandleMinutes;
        private Integer satisfactionScore;
    }

    @Data
    @Schema(description = "时段分布条目")
    public static class HourDistributionItem {
        private Integer hour;
        private Integer issuedCount;
    }
}
