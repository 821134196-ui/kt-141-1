package com.gov.queue.device.adapter;

import com.gov.queue.common.enums.DeviceTypeEnum;
import com.gov.queue.common.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class DeviceAdapterFactory {

    public DeviceAdapter getAdapter(DeviceTypeEnum type) {
        return switch (type) {
            case TICKET_MACHINE -> new TicketMachineAdapter();
            case EVALUATOR -> new EvaluatorAdapter();
            case LED_SCREEN -> new LedScreenAdapter();
            case VOICE_BROADCAST -> new VoiceBroadcastAdapter();
            case CALL_PAD -> new CallPadAdapter();
            default -> throw new BizException("不支持的设备类型");
        };
    }

    public interface DeviceAdapter {
        String getDeviceType();
        Map<String, Object> buildCommand(String action, Map<String, Object> payload);
        default void sendCommand(String deviceCode, Map<String, Object> command) {
            log.info("[设备适配占位] 向设备 {} 发送指令: {}", deviceCode, command);
        }
    }

    public static class TicketMachineAdapter implements DeviceAdapter {
        @Override public String getDeviceType() { return "TICKET_MACHINE"; }
        @Override public Map<String, Object> buildCommand(String action, Map<String, Object> payload) {
            return Map.of("action", action, "payload", payload != null ? payload : Map.of(), "deviceType", getDeviceType());
        }
    }

    public static class EvaluatorAdapter implements DeviceAdapter {
        @Override public String getDeviceType() { return "EVALUATOR"; }
        @Override public Map<String, Object> buildCommand(String action, Map<String, Object> payload) {
            return Map.of("action", action, "payload", payload != null ? payload : Map.of(), "deviceType", getDeviceType());
        }
    }

    public static class LedScreenAdapter implements DeviceAdapter {
        @Override public String getDeviceType() { return "LED_SCREEN"; }
        @Override public Map<String, Object> buildCommand(String action, Map<String, Object> payload) {
            return Map.of("action", action, "payload", payload != null ? payload : Map.of(), "deviceType", getDeviceType());
        }
    }

    public static class VoiceBroadcastAdapter implements DeviceAdapter {
        @Override public String getDeviceType() { return "VOICE_BROADCAST"; }
        @Override public Map<String, Object> buildCommand(String action, Map<String, Object> payload) {
            return Map.of("action", action, "payload", payload != null ? payload : Map.of(), "deviceType", getDeviceType());
        }
    }

    public static class CallPadAdapter implements DeviceAdapter {
        @Override public String getDeviceType() { return "CALL_PAD"; }
        @Override public Map<String, Object> buildCommand(String action, Map<String, Object> payload) {
            return Map.of("action", action, "payload", payload != null ? payload : Map.of(), "deviceType", getDeviceType());
        }
    }
}
