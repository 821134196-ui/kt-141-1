package com.gov.queue.device.controller;

import com.gov.queue.common.result.Result;
import com.gov.queue.device.service.DeviceCommandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "设备适配")
@RestController
@RequestMapping("/api/device")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceCommandService deviceCommandService;

    @Operation(summary = "生成语音播报文本")
    @GetMapping("/voice-text")
    public Result<String> generateVoiceText(@RequestParam String displayNo,
                                            @RequestParam String bizName,
                                            @RequestParam String windowNo) {
        return Result.success(deviceCommandService.generateVoiceText(displayNo, bizName, windowNo));
    }

    @Operation(summary = "设备心跳上报（占位）")
    @PostMapping("/{deviceCode}/heartbeat")
    public Result<Void> heartbeat(@PathVariable String deviceCode,
                                  @RequestParam(required = false) String ip,
                                  @RequestBody(required = false) Map<String, Object> status) {
        deviceCommandService.reportHeartbeat(deviceCode, ip, status);
        return Result.success();
    }

    @Operation(summary = "向LED屏推送叫号信息（占位）")
    @PostMapping("/{deviceCode}/screen/call")
    public Result<Void> sendCallToScreen(@PathVariable String deviceCode,
                                         @RequestParam String displayNo,
                                         @RequestParam String bizName,
                                         @RequestParam String windowNo) {
        deviceCommandService.sendCallToScreen(deviceCode, displayNo, bizName, windowNo);
        return Result.success();
    }

    @Operation(summary = "触发语音播报（占位）")
    @PostMapping("/{deviceCode}/voice")
    public Result<Void> sendVoice(@PathVariable String deviceCode,
                                  @RequestParam String text) {
        deviceCommandService.sendVoiceBroadcast(deviceCode, text);
        return Result.success();
    }
}
