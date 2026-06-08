package com.gov.queue.push.service;

import com.gov.queue.domain.push.dto.WsPushMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WsPushService {

    private final SimpMessagingTemplate messagingTemplate;

    public void pushToHall(Long hallId, WsPushMessage message) {
        String dest = "/topic/hall/" + hallId;
        messagingTemplate.convertAndSend(dest, message);
        log.debug("推送大厅消息: dest={}, type={}", dest, message.getType());
    }

    public void pushToBiz(Long hallId, Long bizId, WsPushMessage message) {
        String dest = "/topic/hall/" + hallId + "/biz/" + bizId;
        messagingTemplate.convertAndSend(dest, message);
        log.debug("推送业务队列消息: dest={}, type={}", dest, message.getType());
    }

    public void pushToUser(String user, WsPushMessage message) {
        messagingTemplate.convertAndSendToUser(user, "/queue/notify", message);
        log.debug("推送用户消息: user={}, type={}", user, message.getType());
    }

    public void pushScreenRefresh(Long hallId, Object screenData) {
        WsPushMessage msg = WsPushMessage.of("SCREEN_REFRESH", hallId, screenData);
        pushToHall(hallId, msg);
    }

    public void pushCallEvent(Long hallId, Long bizId, Object callData) {
        WsPushMessage msg = WsPushMessage.of("CALL", hallId, callData);
        msg.setBizId(bizId);
        pushToBiz(hallId, bizId, msg);
        pushToHall(hallId, msg);
    }

    public void pushQueueUpdate(Long hallId, Long bizId, Object queueData) {
        WsPushMessage msg = WsPushMessage.of("QUEUE_UPDATE", hallId, queueData);
        msg.setBizId(bizId);
        pushToBiz(hallId, bizId, msg);
    }

    public void pushStatusChange(Long hallId, Object statusData) {
        WsPushMessage msg = WsPushMessage.of("STATUS_CHANGE", hallId, statusData);
        pushToHall(hallId, msg);
    }
}
