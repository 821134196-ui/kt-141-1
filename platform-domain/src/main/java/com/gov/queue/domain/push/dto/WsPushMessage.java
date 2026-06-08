package com.gov.queue.domain.push.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "WebSocket推送消息")
public class WsPushMessage {

    @Schema(description = "消息类型: QUEUE_UPDATE-队列更新 CALL-叫号提醒 SCREEN_REFRESH-大屏刷新 STATUS_CHANGE-窗口状态变更")
    private String type;

    @Schema(description = "大厅ID")
    private Long hallId;

    @Schema(description = "业务ID")
    private Long bizId;

    @Schema(description = "消息体")
    private Object payload;

    @Schema(description = "时间戳")
    private LocalDateTime timestamp;

    public static WsPushMessage of(String type, Long hallId, Object payload) {
        WsPushMessage msg = new WsPushMessage();
        msg.setType(type);
        msg.setHallId(hallId);
        msg.setPayload(payload);
        msg.setTimestamp(LocalDateTime.now());
        return msg;
    }
}
