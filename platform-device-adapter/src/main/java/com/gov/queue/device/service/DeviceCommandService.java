package com.gov.queue.device.service;

import com.gov.queue.common.enums.DeviceTypeEnum;
import com.gov.queue.device.adapter.DeviceAdapterFactory;
import com.gov.queue.domain.device.entity.Device;
import com.gov.queue.domain.device.mapper.DeviceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceCommandService {

    private final DeviceMapper deviceMapper;
    private final DeviceAdapterFactory adapterFactory;

    public void sendCallToScreen(String deviceCode, String displayNo, String bizName, String windowNo) {
        Device device = getDevice(deviceCode);
        DeviceAdapterFactory.DeviceAdapter adapter = adapterFactory.getAdapter(DeviceTypeEnum.LED_SCREEN);
        Map<String, Object> cmd = adapter.buildCommand("DISPLAY_CALL",
                Map.of("displayNo", displayNo, "bizName", bizName, "windowNo", windowNo));
        adapter.sendCommand(deviceCode, cmd);
    }

    public void sendVoiceBroadcast(String deviceCode, String text) {
        Device device = getDevice(deviceCode);
        DeviceAdapterFactory.DeviceAdapter adapter = adapterFactory.getAdapter(DeviceTypeEnum.VOICE_BROADCAST);
        Map<String, Object> cmd = adapter.buildCommand("PLAY_VOICE", Map.of("text", text));
        adapter.sendCommand(deviceCode, cmd);
    }

    public String generateVoiceText(String displayNo, String bizName, String windowNo) {
        return String.format("请%s号顾客，到%s号窗口办理%s业务", displayNo, windowNo, bizName);
    }

    public void triggerEvaluation(String deviceCode, Long ticketId, Long windowId) {
        Device device = getDevice(deviceCode);
        DeviceAdapterFactory.DeviceAdapter adapter = adapterFactory.getAdapter(DeviceTypeEnum.EVALUATOR);
        Map<String, Object> cmd = adapter.buildCommand("START_EVALUATION",
                Map.of("ticketId", ticketId, "windowId", windowId));
        adapter.sendCommand(deviceCode, cmd);
    }

    public void sendTicketToPrinter(String deviceCode, Map<String, Object> ticketInfo) {
        Device device = getDevice(deviceCode);
        DeviceAdapterFactory.DeviceAdapter adapter = adapterFactory.getAdapter(DeviceTypeEnum.TICKET_MACHINE);
        Map<String, Object> cmd = adapter.buildCommand("PRINT_TICKET", ticketInfo);
        adapter.sendCommand(deviceCode, cmd);
    }

    public void reportHeartbeat(String deviceCode, String ip, Map<String, Object> status) {
        Device device = getDevice(deviceCode);
        if (device != null) {
            device.setLastHeartbeat(java.time.LocalDateTime.now());
            if (ip != null) device.setIpAddress(ip);
            deviceMapper.updateById(device);
            log.info("设备心跳上报: deviceCode={}, status={}", deviceCode, status);
        }
    }

    private Device getDevice(String deviceCode) {
        return deviceMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceCode, deviceCode));
    }
}
