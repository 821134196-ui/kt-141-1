package com.gov.queue.hall.controller;

import com.gov.queue.common.result.Result;
import com.gov.queue.domain.hall.entity.ServiceHall;
import com.gov.queue.hall.service.HallService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "大厅管理")
@RestController
@RequestMapping("/api/hall")
@RequiredArgsConstructor
public class HallController {

    private final HallService hallService;

    @Operation(summary = "创建大厅")
    @PostMapping
    public Result<ServiceHall> create(@RequestBody ServiceHall hall) {
        return Result.success(hallService.create(hall));
    }

    @Operation(summary = "更新大厅")
    @PutMapping
    public Result<ServiceHall> update(@RequestBody ServiceHall hall) {
        return Result.success(hallService.update(hall));
    }

    @Operation(summary = "获取大厅详情")
    @GetMapping("/{id}")
    public Result<ServiceHall> getById(@PathVariable Long id) {
        return Result.success(hallService.getById(id));
    }

    @Operation(summary = "查询大厅列表")
    @GetMapping("/list")
    public Result<List<ServiceHall>> list(@RequestParam(required = false) Integer status) {
        return Result.success(hallService.listByStatus(status));
    }
}
