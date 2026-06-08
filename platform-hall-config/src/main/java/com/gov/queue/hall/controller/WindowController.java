package com.gov.queue.hall.controller;

import com.gov.queue.common.enums.WindowStatusEnum;
import com.gov.queue.common.result.Result;
import com.gov.queue.domain.hall.entity.ServiceWindow;
import com.gov.queue.hall.service.WindowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "窗口管理")
@RestController
@RequestMapping("/api/window")
@RequiredArgsConstructor
public class WindowController {

    private final WindowService windowService;

    @Operation(summary = "创建窗口")
    @PostMapping
    public Result<ServiceWindow> create(@RequestBody ServiceWindow window) {
        return Result.success(windowService.create(window));
    }

    @Operation(summary = "更新窗口")
    @PutMapping
    public Result<ServiceWindow> update(@RequestBody ServiceWindow window) {
        return Result.success(windowService.update(window));
    }

    @Operation(summary = "获取窗口详情")
    @GetMapping("/{id}")
    public Result<ServiceWindow> getById(@PathVariable Long id) {
        return Result.success(windowService.getById(id));
    }

    @Operation(summary = "查询窗口列表")
    @GetMapping("/list")
    public Result<List<ServiceWindow>> list(@RequestParam Long hallId,
                                            @RequestParam(required = false) Long floorId,
                                            @RequestParam(required = false) Integer status) {
        return Result.success(windowService.listByHall(hallId, floorId, status));
    }

    @Operation(summary = "变更窗口状态")
    @PostMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        WindowStatusEnum statusEnum = WindowStatusEnum.of(status);
        if (statusEnum == null) {
            return Result.fail("无效的窗口状态");
        }
        windowService.changeStatus(id, statusEnum);
        return Result.success();
    }

    @Operation(summary = "窗口绑定工作人员")
    @PostMapping("/{id}/bind-staff")
    public Result<Void> bindStaff(@PathVariable Long id,
                                  @RequestParam Long staffId,
                                  @RequestParam String staffName) {
        windowService.bindStaff(id, staffId, staffName);
        return Result.success();
    }

    @Operation(summary = "窗口绑定业务类型")
    @PostMapping("/{id}/bind-biz")
    public Result<Void> bindBusiness(@PathVariable Long id, @RequestBody List<Long> bizIds) {
        windowService.bindBusiness(id, bizIds);
        return Result.success();
    }

    @Operation(summary = "查询窗口绑定的业务ID列表")
    @GetMapping("/{id}/biz-ids")
    public Result<List<Long>> listBizIds(@PathVariable Long id) {
        return Result.success(windowService.listBizIdsByWindow(id));
    }
}
